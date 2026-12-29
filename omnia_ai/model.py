import torch
from torch import nn
from .config import BrainConfig

class NeuralBlock(nn.Module):
    def __init__(self, config):
        super().__init__()
        h = config.hidden_size
        self.norm1 = nn.LayerNorm(h)
        self.attn = nn.MultiheadAttention(h, config.num_heads, dropout=config.dropout, batch_first=True)
        self.norm2 = nn.LayerNorm(h)
        self.mlp = nn.Sequential(
            nn.Linear(h, config.intermediate_size),
            nn.GELU(),
            nn.Linear(config.intermediate_size, h),
            nn.Dropout(config.dropout),
        )

    def forward(self, x, causal_mask, key_padding_mask=None):
        z = self.norm1(x)
        a, _ = self.attn(z, z, z, attn_mask=causal_mask,
                         key_padding_mask=key_padding_mask, need_weights=False)
        x = x + a
        return x + self.mlp(self.norm2(x))

class OmniaBrain(nn.Module):
    """Brain-inspired multimodal sequence model; not a biological brain emulation."""
    def __init__(self, config=None):
        super().__init__()
        self.config = config or BrainConfig()
        c = self.config
        self.token_embedding = nn.Embedding(c.vocab_size, c.hidden_size, padding_idx=0)
        self.position_embedding = nn.Embedding(c.max_sequence_length, c.hidden_size)
        self.modality_adapters = nn.ModuleDict({
            name: nn.Sequential(nn.Linear(dim, c.hidden_size), nn.LayerNorm(c.hidden_size))
            for name, dim in c.modality_dims.items()
        })
        self.blocks = nn.ModuleList([NeuralBlock(c) for _ in range(c.num_layers)])
        self.memory = nn.Parameter(torch.randn(1, c.memory_slots, c.hidden_size) * 0.02)
        self.memory_norm = nn.LayerNorm(c.hidden_size)
        self.memory_attention = nn.MultiheadAttention(c.hidden_size, c.num_heads,
                                                      dropout=c.dropout, batch_first=True)
        self.final_norm = nn.LayerNorm(c.hidden_size)
        self.text_head = nn.Linear(c.hidden_size, c.vocab_size, bias=False)
        self.classification_head = nn.Linear(c.hidden_size, c.num_classes)
        self.numeric_head = nn.Linear(c.hidden_size, 1)
        self.action_head = nn.Linear(c.hidden_size, c.action_size)
        self.embedding_head = nn.Linear(c.hidden_size, c.hidden_size)
        self.dropout = nn.Dropout(c.dropout)
        self.apply(self._init_weights)
        self.text_head.weight = self.token_embedding.weight

    @staticmethod
    def _init_weights(module):
        if isinstance(module, nn.Linear):
            nn.init.normal_(module.weight, mean=0.0, std=0.02)
            if module.bias is not None:
                nn.init.zeros_(module.bias)
        elif isinstance(module, nn.Embedding):
            nn.init.normal_(module.weight, mean=0.0, std=0.02)

    def forward(self, input_ids, attention_mask=None, modality_inputs=None):
        if input_ids.ndim != 2:
            raise ValueError("input_ids must have shape [batch, sequence]")
        batch, length = input_ids.shape
        if length > self.config.max_sequence_length:
            raise ValueError("Sequence exceeds max_sequence_length")
        token_states = self.token_embedding(input_ids)
        modality_states = []
        if modality_inputs:
            for name, values in modality_inputs.items():
                if name not in self.modality_adapters:
                    raise ValueError(f"Unsupported modality: {name}")
                if values.ndim != 3 or values.shape[0] != batch:
                    raise ValueError(f"{name} must have shape [batch, sequence, features]")
                expected = self.config.modality_dims[name]
                if values.shape[-1] != expected:
                    raise ValueError(f"{name} feature dimension must be {expected}")
                projected = self.modality_adapters[name](values.to(device=input_ids.device, dtype=token_states.dtype))
                modality_states.append(projected)
        modality_length = sum(state.shape[1] for state in modality_states)
        total_length = length + modality_length
        if total_length > self.config.max_sequence_length:
            raise ValueError("Combined text and modality sequence exceeds max_sequence_length")
        states = torch.cat(modality_states + [token_states], dim=1) if modality_states else token_states
        positions = torch.arange(total_length, device=input_ids.device).unsqueeze(0)
        x = states + self.position_embedding(positions)
        causal_mask = torch.triu(torch.ones(total_length, total_length, device=x.device,
                                            dtype=torch.bool), diagonal=1)
        padding_mask = None
        if attention_mask is not None:
            if attention_mask.shape != (batch, length):
                raise ValueError("attention_mask must match input_ids")
            if modality_length:
                prefix = torch.ones(batch, modality_length, device=x.device, dtype=attention_mask.dtype)
                attention_mask = torch.cat([prefix, attention_mask], dim=1)
            padding_mask = attention_mask == 0
        for block in self.blocks:
            x = block(x, causal_mask, padding_mask)
        memory = self.memory.expand(batch, -1, -1)
        query = self.memory_norm(x)
        recalled, _ = self.memory_attention(query, memory, memory, need_weights=False)
        x = self.final_norm(x + recalled)
        text_states = x[:, modality_length:]
        pooled = text_states.mean(dim=1)
        return {
            "logits": self.text_head(text_states),
            "classification": self.classification_head(pooled),
            "numeric": self.numeric_head(pooled).squeeze(-1),
            "actions": self.action_head(pooled),
            "embedding": nn.functional.normalize(self.embedding_head(pooled), dim=-1),
            "hidden_states": x,
        }

    @torch.inference_mode()
    def generate(self, input_ids, max_new_tokens=128, temperature=0.8, top_k=40):
        if max_new_tokens < 0 or temperature <= 0 or top_k < 0:
            raise ValueError("Invalid generation parameters")
        self.eval()
        result = input_ids
        for _ in range(max_new_tokens):
            context = result[:, -self.config.max_sequence_length:]
            logits = self(context)["logits"][:, -1, :] / temperature
            if top_k:
                k = min(top_k, logits.shape[-1])
                threshold = torch.topk(logits, k).values[:, -1, None]
                logits = logits.masked_fill(logits < threshold, float("-inf"))
            probs = torch.softmax(logits, dim=-1)
            next_token = torch.multinomial(probs, num_samples=1)
            result = torch.cat([result, next_token], dim=1)
        return result

    def save_checkpoint(self, path):
        torch.save({"config": self.config.to_dict(), "state_dict": self.state_dict()}, path)

    @classmethod
    def load_checkpoint(cls, path, map_location="cpu"):
        payload = torch.load(path, map_location=map_location, weights_only=False)
        model = cls(BrainConfig(**payload["config"]))
        model.load_state_dict(payload["state_dict"])
        return model
