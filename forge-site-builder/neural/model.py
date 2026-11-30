import math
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
    key_value_heads: int = 4
    intermediate_size: int = 1024
    max_sequence_length: int = 4096
    dropout: float = 0.0
    norm_epsilon: float = 1e-5
    rope_theta: float = 10000.0
    init_std: float = 0.02
    init_seed: int = 2026
    gradient_checkpointing: bool = True

    @property
    def head_size(self) -> int:
        if self.hidden_size % self.attention_heads:
            raise ValueError("hidden_size must be divisible by attention_heads")
        return self.hidden_size // self.attention_heads

    @property
    def kv_groups(self) -> int:
        if self.attention_heads % self.key_value_heads:
            raise ValueError("attention_heads must be divisible by key_value_heads")
        return self.attention_heads // self.key_value_heads

    @staticmethod
    def estimated_parameter_count(config: "ForgeConfig") -> int:
        hidden = config.hidden_size
        kv_width = config.key_value_heads * config.head_size
        per_block = (
            2 * hidden * hidden
            + 2 * hidden * kv_width
            + 2 * hidden * config.intermediate_size
            + 2 * config.head_size
            + 4 * hidden
        )
        return per_block * config.layers + config.vocab_size * hidden + 2 * hidden


class RotaryEmbedding(nn.Module):
    def __init__(self, head_size: int, theta: float):
        super().__init__()
        if head_size % 2:
            raise ValueError("head_size must be even for rotary embeddings")
        inverse_frequency = 1.0 / (
            theta ** (torch.arange(0, head_size, 2, dtype=torch.float32) / head_size)
        )
        self.register_buffer("inverse_frequency", inverse_frequency, persistent=False)

    def forward(self, length: int, device: torch.device, dtype: torch.dtype):
        positions = torch.arange(length, device=device, dtype=torch.float32)
        frequencies = torch.outer(positions, self.inverse_frequency.to(device))
        cosine = frequencies.cos()[None, None, :, :].to(dtype)
        sine = frequencies.sin()[None, None, :, :].to(dtype)
        return cosine, sine


def apply_rotary(x: torch.Tensor, cosine: torch.Tensor, sine: torch.Tensor) -> torch.Tensor:
    even = x[..., 0::2]
    odd = x[..., 1::2]
    rotated = torch.stack(
        (even * cosine - odd * sine, even * sine + odd * cosine),
        dim=-1,
    )
    return rotated.flatten(-2)


class GroupedQueryAttention(nn.Module):
    def __init__(self, config: ForgeConfig):
        super().__init__()
        self.query_heads = config.attention_heads
        self.key_value_heads = config.key_value_heads
        self.groups = config.kv_groups
        self.head_size = config.head_size
        self.hidden_size = config.hidden_size
        self.dropout = config.dropout

        query_width = self.query_heads * self.head_size
        key_value_width = self.key_value_heads * self.head_size

        self.query = nn.Linear(self.hidden_size, query_width, bias=False)
        self.key = nn.Linear(self.hidden_size, key_value_width, bias=False)
        self.value = nn.Linear(self.hidden_size, key_value_width, bias=False)
        self.output = nn.Linear(query_width, self.hidden_size, bias=False)

        self.query_norm = nn.RMSNorm(self.head_size, eps=config.norm_epsilon)
        self.key_norm = nn.RMSNorm(self.head_size, eps=config.norm_epsilon)

    def forward(
        self,
        hidden_states: torch.Tensor,
        cosine: torch.Tensor,
        sine: torch.Tensor,
    ) -> torch.Tensor:
        batch, sequence, _ = hidden_states.shape

        query = self.query(hidden_states).view(
            batch, sequence, self.query_heads, self.head_size
        ).transpose(1, 2)
        key = self.key(hidden_states).view(
            batch, sequence, self.key_value_heads, self.head_size
        ).transpose(1, 2)
        value = self.value(hidden_states).view(
            batch, sequence, self.key_value_heads, self.head_size
        ).transpose(1, 2)

        query = self.query_norm(query)
        key = self.key_norm(key)
        query = apply_rotary(query, cosine, sine)
        key = apply_rotary(key, cosine, sine)

        if self.groups > 1:
            key = key.repeat_interleave(self.groups, dim=1)
            value = value.repeat_interleave(self.groups, dim=1)

        attention = F.scaled_dot_product_attention(
            query,
            key,
            value,
            is_causal=True,
            dropout_p=self.dropout if self.training else 0.0,
        )
        attention = attention.transpose(1, 2).contiguous().view(
            batch, sequence, self.hidden_size
        )
        return self.output(attention)


class PreNormBlock(nn.Module):
    def __init__(self, config: ForgeConfig):
        super().__init__()
        self.attention_norm = nn.LayerNorm(
            config.hidden_size,
            eps=config.norm_epsilon,
        )
        self.attention = GroupedQueryAttention(config)
        self.feed_forward_norm = nn.LayerNorm(
            config.hidden_size,
            eps=config.norm_epsilon,
        )
        self.feed_forward_in = nn.Linear(
            config.hidden_size,
            config.intermediate_size,
            bias=False,
        )
        self.feed_forward_out = nn.Linear(
            config.intermediate_size,
            config.hidden_size,
            bias=False,
        )
        self.dropout = nn.Dropout(config.dropout)

    def forward(
        self,
        hidden_states: torch.Tensor,
        cosine: torch.Tensor,
        sine: torch.Tensor,
    ) -> torch.Tensor:
        attention_input = self.attention_norm(hidden_states)
        attention_output = self.attention(
            attention_input,
            cosine,
            sine,
        )
        hidden_states = hidden_states + self.dropout(attention_output)

        feed_forward_input = self.feed_forward_norm(hidden_states)
        feed_forward_output = self.feed_forward_in(feed_forward_input)
        feed_forward_output = F.gelu(feed_forward_output, approximate="tanh")
        feed_forward_output = self.feed_forward_out(feed_forward_output)
        return hidden_states + self.dropout(feed_forward_output)


class ForgeCodeModel(nn.Module):
    def __init__(self, config: Optional[ForgeConfig] = None):
        super().__init__()
        self.config = config or ForgeConfig()
        self._validate_config(self.config)

        with torch.random.fork_rng(devices=[]):
            torch.manual_seed(self.config.init_seed)
            self.token_embeddings = nn.Embedding(
                self.config.vocab_size,
                self.config.hidden_size,
            )
            self.rotary = RotaryEmbedding(
                self.config.head_size,
                self.config.rope_theta,
            )
            self.blocks = nn.ModuleList(
                [PreNormBlock(self.config) for _ in range(self.config.layers)]
            )
            self.final_norm = nn.LayerNorm(
                self.config.hidden_size,
                eps=self.config.norm_epsilon,
            )
            self._initialize_weights()

    @staticmethod
    def _validate_config(config: ForgeConfig) -> None:
        if config.vocab_size < 8:
            raise ValueError("vocab_size must be at least 8")
        if config.layers < 1:
            raise ValueError("layers must be at least 1")
        if config.hidden_size < 1 or config.intermediate_size < 1:
            raise ValueError("hidden and intermediate sizes must be positive")
        if config.attention_heads < 1 or config.key_value_heads < 1:
            raise ValueError("attention head counts must be positive")
        if config.hidden_size % config.attention_heads:
            raise ValueError("hidden_size must be divisible by attention_heads")
        if config.attention_heads % config.key_value_heads:
            raise ValueError("attention_heads must be divisible by key_value_heads")
        if config.head_size % 2:
            raise ValueError("head_size must be even for RoPE")
        if config.max_sequence_length < 2:
            raise ValueError("max_sequence_length must be at least 2")
        if config.init_std <= 0 or config.norm_epsilon <= 0:
            raise ValueError("initialization standard deviation and norm epsilon must be positive")
        if not 0.0 <= config.dropout < 1.0:
            raise ValueError("dropout must be in [0, 1)")

    def _initialize_weights(self) -> None:
        residual_std = self.config.init_std / math.sqrt(2.0 * self.config.layers)

        nn.init.normal_(
            self.token_embeddings.weight,
            mean=0.0,
            std=self.config.init_std,
        )
        nn.init.ones_(self.final_norm.weight)
        nn.init.zeros_(self.final_norm.bias)

        for block in self.blocks:
            attention = block.attention
            for projection in (attention.query, attention.key, attention.value):
                nn.init.normal_(
                    projection.weight,
                    mean=0.0,
                    std=self.config.init_std,
                )

            nn.init.normal_(
                attention.output.weight,
                mean=0.0,
                std=residual_std,
            )
            nn.init.ones_(attention.query_norm.weight)
            nn.init.ones_(attention.key_norm.weight)

            nn.init.normal_(
                block.feed_forward_in.weight,
                mean=0.0,
                std=self.config.init_std,
            )
            nn.init.normal_(
                block.feed_forward_out.weight,
                mean=0.0,
                std=residual_std,
            )

            for norm in (block.attention_norm, block.feed_forward_norm):
                nn.init.ones_(norm.weight)
                nn.init.zeros_(norm.bias)

    def forward(
        self,
        input_ids: torch.Tensor,
        labels: Optional[torch.Tensor] = None,
    ):
        if input_ids.ndim != 2:
            raise ValueError("input_ids must have shape [batch, sequence]")
        if input_ids.shape[1] < 1:
            raise ValueError("input sequence cannot be empty")
        if input_ids.shape[1] > self.config.max_sequence_length:
            raise ValueError("input sequence exceeds max_sequence_length")
        if input_ids.dtype not in (torch.int32, torch.int64):
            raise TypeError("input_ids must use int32 or int64")
        if labels is not None and labels.shape != input_ids.shape:
            raise ValueError("labels must have the same shape as input_ids")
        if labels is not None and input_ids.shape[1] < 2:
            raise ValueError("at least two tokens are required when labels are supplied")
        if labels is not None and labels.dtype != torch.int64:
            raise TypeError("labels must use int64")

        sequence = input_ids.shape[1]
        cosine, sine = self.rotary(
            sequence,
            input_ids.device,
            self.token_embeddings.weight.dtype,
        )
        hidden_states = self.token_embeddings(input_ids)

        for block in self.blocks:
            if (
                self.training
                and self.config.gradient_checkpointing
                and torch.is_grad_enabled()
            ):
                hidden_states = checkpoint(
                    block,
                    hidden_states,
                    cosine,
                    sine,
                    use_reentrant=False,
                )
            else:
                hidden_states = block(hidden_states, cosine, sine)

        logits = F.linear(
            self.final_norm(hidden_states),
            self.token_embeddings.weight,
        )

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

    def initialization_report(self) -> dict:
        residual_std = self.config.init_std / math.sqrt(2.0 * self.config.layers)
        return {
            "initialization": "deterministic_scaled_normal_preln",
            "seed": self.config.init_seed,
            "input_embedding_std": self.config.init_std,
            "residual_projection_std": residual_std,
            "estimated_parameters": ForgeConfig.estimated_parameter_count(self.config),
            "actual_parameters": self.parameter_count(),
            "trained": False,
        }
