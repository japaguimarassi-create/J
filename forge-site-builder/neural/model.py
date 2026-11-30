from dataclasses import dataclass
from typing import Optional

import torch
from torch import nn
from torch.nn import functional as F
from torch.utils.checkpoint import checkpoint


@dataclass
class ForgeConfig:
    vocab_size: int = 16384
    hidden_size: int = 512
    layers: int = 256
    attention_heads: int = 8
    intermediate_size: int = 1024
    max_sequence_length: int = 4096
    dropout: float = 0.0
    layer_norm_epsilon: float = 1e-5
    rope_theta: float = 10000.0
    gradient_checkpointing: bool = True

    @property
    def head_size(self) -> int:
        if self.hidden_size % self.attention_heads:
            raise ValueError("hidden_size must be divisible by attention_heads")
        return self.hidden_size // self.attention_heads

    @property
    def deepnorm_alpha(self) -> float:
        return (2.0 * self.layers) ** 0.25

    @property
    def deepnorm_beta(self) -> float:
        return (8.0 * self.layers) ** -0.25


class RotaryEmbedding(nn.Module):
    def __init__(self, head_size: int, theta: float):
        super().__init__()
        if head_size % 2:
            raise ValueError("head_size must be even for rotary embeddings")
        inv_freq = 1.0 / (theta ** (torch.arange(0, head_size, 2).float() / head_size))
        self.register_buffer("inv_freq", inv_freq, persistent=False)

    def forward(self, length: int, device: torch.device, dtype: torch.dtype):
        positions = torch.arange(length, device=device, dtype=self.inv_freq.dtype)
        frequencies = torch.outer(positions, self.inv_freq.to(device))
        return frequencies.cos().to(dtype), frequencies.sin().to(dtype)


def apply_rotary(x: torch.Tensor, cos: torch.Tensor, sin: torch.Tensor) -> torch.Tensor:
    cos = cos[None, None, :, :]
    sin = sin[None, None, :, :]
    even = x[..., 0::2]
    odd = x[..., 1::2]
    rotated = torch.stack((even * cos - odd * sin, even * sin + odd * cos), dim=-1)
    return rotated.flatten(-2)


class CausalSelfAttention(nn.Module):
    def __init__(self, config: ForgeConfig):
        super().__init__()
        self.heads = config.attention_heads
        self.head_size = config.head_size
        self.hidden_size = config.hidden_size
        self.dropout = config.dropout
        self.q_proj = nn.Linear(config.hidden_size, config.hidden_size, bias=False)
        self.k_proj = nn.Linear(config.hidden_size, config.hidden_size, bias=False)
        self.v_proj = nn.Linear(config.hidden_size, config.hidden_size, bias=False)
        self.out_proj = nn.Linear(config.hidden_size, config.hidden_size, bias=False)
        self.rope = RotaryEmbedding(self.head_size, config.rope_theta)

    def forward(self, x: torch.Tensor) -> torch.Tensor:
        batch, length, _ = x.shape
        shape = (batch, length, self.heads, self.head_size)
        q = self.q_proj(x).view(shape).transpose(1, 2)
        k = self.k_proj(x).view(shape).transpose(1, 2)
        v = self.v_proj(x).view(shape).transpose(1, 2)
        cos, sin = self.rope(length, x.device, q.dtype)
        q = apply_rotary(q, cos, sin)
        k = apply_rotary(k, cos, sin)
        context = F.scaled_dot_product_attention(
            q,
            k,
            v,
            is_causal=True,
            dropout_p=self.dropout if self.training else 0.0,
        )
        context = context.transpose(1, 2).contiguous().view(batch, length, self.hidden_size)
        return self.out_proj(context)


class DeepNormBlock(nn.Module):
    def __init__(self, config: ForgeConfig):
        super().__init__()
        self.alpha = config.deepnorm_alpha
        self.attention_norm = nn.LayerNorm(config.hidden_size, eps=config.layer_norm_epsilon)
        self.attention = CausalSelfAttention(config)
        self.feed_forward_norm = nn.LayerNorm(config.hidden_size, eps=config.layer_norm_epsilon)
        self.feed_forward_in = nn.Linear(config.hidden_size, config.intermediate_size, bias=False)
        self.feed_forward_out = nn.Linear(config.intermediate_size, config.hidden_size, bias=False)
        self.dropout = nn.Dropout(config.dropout)

    def forward(self, x: torch.Tensor) -> torch.Tensor:
        x = self.attention_norm(self.alpha * x + self.attention(x))
        hidden = F.gelu(self.feed_forward_in(x), approximate="tanh")
        hidden = self.feed_forward_out(self.dropout(hidden))
        return self.feed_forward_norm(self.alpha * x + hidden)


class ForgeCodeModel(nn.Module):
    def __init__(self, config: Optional[ForgeConfig] = None):
        super().__init__()
        self.config = config or ForgeConfig()
        if self.config.layers < 1:
            raise ValueError("layers must be >= 1")
        if self.config.hidden_size % self.config.attention_heads:
            raise ValueError("hidden_size must be divisible by attention_heads")
        self.token_embeddings = nn.Embedding(self.config.vocab_size, self.config.hidden_size)
        self.blocks = nn.ModuleList([DeepNormBlock(self.config) for _ in range(self.config.layers)])
        self.final_norm = nn.LayerNorm(self.config.hidden_size, eps=self.config.layer_norm_epsilon)
        self.apply(self._initialize)
        self._initialize_deepnorm_branches()

    def _initialize(self, module: nn.Module) -> None:
        if isinstance(module, nn.Linear):
            nn.init.xavier_normal_(module.weight)
        elif isinstance(module, nn.Embedding):
            nn.init.normal_(module.weight, mean=0.0, std=self.config.hidden_size ** -0.5)
        elif isinstance(module, nn.LayerNorm):
            nn.init.ones_(module.weight)
            nn.init.zeros_(module.bias)

    def _initialize_deepnorm_branches(self) -> None:
        beta = self.config.deepnorm_beta
        for block in self.blocks:
            nn.init.xavier_normal_(block.attention.q_proj.weight, gain=1.0)
            nn.init.xavier_normal_(block.attention.k_proj.weight, gain=1.0)
            nn.init.xavier_normal_(block.attention.v_proj.weight, gain=beta)
            nn.init.xavier_normal_(block.attention.out_proj.weight, gain=beta)
            nn.init.xavier_normal_(block.feed_forward_in.weight, gain=beta)
            nn.init.xavier_normal_(block.feed_forward_out.weight, gain=beta)

    def forward(self, input_ids: torch.Tensor, labels: Optional[torch.Tensor] = None):
        if input_ids.ndim != 2:
            raise ValueError("input_ids must have shape [batch, sequence]")
        if input_ids.shape[1] > self.config.max_sequence_length:
            raise ValueError("input sequence exceeds max_sequence_length")
        x = self.token_embeddings(input_ids)
        for block in self.blocks:
            if self.training and self.config.gradient_checkpointing and torch.is_grad_enabled():
                x = checkpoint(block, x, use_reentrant=False)
            else:
                x = block(x)
        logits = F.linear(self.final_norm(x), self.token_embeddings.weight)
        loss = None
        if labels is not None:
            loss = F.cross_entropy(
                logits[:, :-1, :].contiguous().view(-1, self.config.vocab_size),
                labels[:, 1:].contiguous().view(-1),
                ignore_index=-100,
            )
        return {"logits": logits, "loss": loss}

    def parameter_count(self) -> int:
        return sum(parameter.numel() for parameter in self.parameters())
