import torch
import torch.nn as nn
import torch.nn.functional as F
from torch.utils.checkpoint import checkpoint

from .config import ModelConfig
from .unicode_codec import EOS_ID, SURROGATE_END, SURROGATE_START, UNICODE_MAX


def split_codepoints(ids):
    high = (ids >> 14) & 127
    middle = (ids >> 7) & 127
    low = ids & 127
    return high, middle, low


def sample_logits(logits, temperature=0.8, top_k=40):
    if temperature <= 0:
        return torch.argmax(logits, dim=-1, keepdim=True)
    logits = logits / max(float(temperature), 1e-5)
    if top_k and top_k > 0:
        k = min(int(top_k), logits.size(-1))
        values, _ = torch.topk(logits, k, dim=-1)
        cutoff = values[..., -1, None]
        logits = logits.masked_fill(logits < cutoff, float("-inf"))
    probabilities = torch.softmax(logits, dim=-1)
    return torch.multinomial(probabilities, num_samples=1)


class CausalSelfAttention(nn.Module):
    def __init__(self, config):
        super().__init__()
        self.n_heads = config.n_heads
        self.head_dim = config.d_model // config.n_heads
        self.qkv = nn.Linear(config.d_model, 3 * config.d_model, bias=False)
        self.proj = nn.Linear(config.d_model, config.d_model, bias=False)
        self.dropout = config.dropout

    def forward(self, x):
        batch, length, width = x.shape
        q, k, v = self.qkv(x).chunk(3, dim=-1)
        q = q.view(batch, length, self.n_heads, self.head_dim).transpose(1, 2)
        k = k.view(batch, length, self.n_heads, self.head_dim).transpose(1, 2)
        v = v.view(batch, length, self.n_heads, self.head_dim).transpose(1, 2)
        out = F.scaled_dot_product_attention(
            q,
            k,
            v,
            dropout_p=self.dropout if self.training else 0.0,
            is_causal=True,
        )
        out = out.transpose(1, 2).contiguous().view(batch, length, width)
        return self.proj(out)


class TransformerBlock(nn.Module):
    def __init__(self, config):
        super().__init__()
        inner = config.d_model * config.ffn_multiplier
        self.norm1 = nn.LayerNorm(config.d_model)
        self.attention = CausalSelfAttention(config)
        self.norm2 = nn.LayerNorm(config.d_model)
        self.mlp = nn.Sequential(
            nn.Linear(config.d_model, inner, bias=False),
            nn.GELU(),
            nn.Linear(inner, config.d_model, bias=False),
        )
        self.dropout = nn.Dropout(config.dropout)

    def forward(self, x):
        x = x + self.dropout(self.attention(self.norm1(x)))
        x = x + self.dropout(self.mlp(self.norm2(x)))
        return x


class CharacterTransformer(nn.Module):
    def __init__(self, config: ModelConfig):
        super().__init__()
        config.validate()
        self.config = config
        width = config.d_model

        # A Unicode scalar is one timestep, represented by three 7-bit components.
        self.high_embedding = nn.Embedding(128, width)
        self.middle_embedding = nn.Embedding(128, width)
        self.low_embedding = nn.Embedding(128, width)
        self.position_embedding = nn.Embedding(config.max_seq_len, width)

        self.blocks = nn.ModuleList(
            [TransformerBlock(config) for _ in range(config.n_layers)]
        )
        self.final_norm = nn.LayerNorm(width)

        # Factorized conditional prediction: P(high) P(middle|high) P(low|high,middle).
        self.high_head = nn.Linear(width, 128)
        self.middle_head = nn.Linear(width, 128)
        self.low_head = nn.Linear(width, 128)

        self.apply(self._initialize)

    @staticmethod
    def _initialize(module):
        if isinstance(module, nn.Linear):
            nn.init.normal_(module.weight, mean=0.0, std=0.02)
            if module.bias is not None:
                nn.init.zeros_(module.bias)
        elif isinstance(module, nn.Embedding):
            nn.init.normal_(module.weight, mean=0.0, std=0.02)

    def parameter_count(self):
        return sum(parameter.numel() for parameter in self.parameters())

    def forward(self, input_ids, targets=None):
        if input_ids.ndim != 2:
            raise ValueError("input_ids must have shape [batch, sequence].")
        batch, length = input_ids.shape
        if length > self.config.max_seq_len:
            raise ValueError(
                f"Input length {length} exceeds max_seq_len={self.config.max_seq_len}."
            )

        high, middle, low = split_codepoints(input_ids)
        positions = torch.arange(length, device=input_ids.device).unsqueeze(0)
        x = (
            self.high_embedding(high)
            + self.middle_embedding(middle)
            + self.low_embedding(low)
            + self.position_embedding(positions)
        )

        for block in self.blocks:
            if self.training and self.config.gradient_checkpointing:
                x = checkpoint(block, x, use_reentrant=False)
            else:
                x = block(x)

        hidden = self.final_norm(x)
        high_logits = self.high_head(hidden)

        if targets is None:
            return {"high": high_logits, "hidden": hidden}

        target_high, target_middle, target_low = split_codepoints(targets)
        middle_context = hidden + self.high_embedding(target_high)
        middle_logits = self.middle_head(middle_context)
        low_context = middle_context + self.middle_embedding(target_middle)
        low_logits = self.low_head(low_context)

        high_loss = F.cross_entropy(
            high_logits.reshape(-1, 128), target_high.reshape(-1)
        )
        middle_loss = F.cross_entropy(
            middle_logits.reshape(-1, 128), target_middle.reshape(-1)
        )
        low_loss = F.cross_entropy(
            low_logits.reshape(-1, 128), target_low.reshape(-1)
        )
        return {
            "loss": (high_loss + middle_loss + low_loss) / 3.0,
            "high_loss": high_loss.detach(),
            "middle_loss": middle_loss.detach(),
            "low_loss": low_loss.detach(),
        }

    @torch.no_grad()
    def generate(self, input_ids, max_new_tokens=256, temperature=0.8, top_k=40):
        self.eval()
        result = input_ids
        for _ in range(max_new_tokens):
            context = result[:, -self.config.max_seq_len :]
            outputs = self(context)
            hidden = outputs["hidden"][:, -1, :]
            high_logits = outputs["high"][:, -1, :].float()
            high_logits[:, 69:] = float("-inf")
            high = sample_logits(high_logits, temperature, top_k)
            high_value = int(high.item())

            if high_value == 68:
                next_id = EOS_ID
            else:
                high_embed = self.high_embedding(high).squeeze(1)
                middle_logits = self.middle_head(hidden + high_embed).float()
                if high_value == 3:
                    middle_logits[:, 48:64] = float("-inf")
                middle = sample_logits(middle_logits, temperature, top_k)
                middle_value = int(middle.item())

                middle_embed = self.middle_embedding(middle).squeeze(1)
                low_context = hidden + high_embed + middle_embed
                low_logits = self.low_head(low_context).float()
                low = sample_logits(low_logits, temperature, top_k)
                low_value = int(low.item())

                next_id = (high_value << 14) | (middle_value << 7) | low_value
                if next_id > UNICODE_MAX or SURROGATE_START <= next_id <= SURROGATE_END:
                    next_id = 0xFFFD

            next_tensor = torch.tensor([[next_id]], dtype=result.dtype, device=result.device)
            result = torch.cat((result, next_tensor), dim=1)
            if next_id == EOS_ID:
                break
        return result
