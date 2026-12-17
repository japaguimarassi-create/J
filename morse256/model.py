from __future__ import annotations

import torch
from torch import nn

from .codec import BOS, SYMBOL_BASE


class Morse256(nn.Module):
    """Six recurrent layers, 256 hidden units, and four output classes."""

    def __init__(self, hidden_size: int = 256, layers: int = 6, dropout: float = 0.05):
        super().__init__()
        self.hidden_size = hidden_size
        self.layers = layers
        self.embedding = nn.Embedding(261, hidden_size)
        self.core = nn.GRU(
            input_size=hidden_size,
            hidden_size=hidden_size,
            num_layers=layers,
            batch_first=True,
            dropout=dropout if layers > 1 else 0.0,
        )
        self.norm = nn.LayerNorm(hidden_size)
        self.output = nn.Linear(hidden_size, 4)

    def forward(self, tokens: torch.Tensor) -> torch.Tensor:
        hidden, _ = self.core(self.embedding(tokens))
        return self.output(self.norm(hidden))

    def sample(self, prompt: str, max_new_tokens: int, temperature: float = 1.0):
        device = next(self.parameters()).device
        source = list(prompt.encode("utf-8")) + [BOS]
        tokens = torch.tensor([source], dtype=torch.long, device=device)
        _, state = self.core(self.embedding(tokens))
        current = tokens[:, -1:]
        generated = []
        log_probs = []
        for _ in range(max_new_tokens):
            out, state = self.core(self.embedding(current), state)
            logits = self.output(self.norm(out[:, -1])) / max(temperature, 1e-4)
            distribution = torch.distributions.Categorical(logits=logits)
            token = distribution.sample()
            generated.append(int(token.item()))
            log_probs.append(distribution.log_prob(token).squeeze(0))
            current = token.view(1, 1) + SYMBOL_BASE
            if len(generated) >= 9 and generated[-9:] == [3] + [0] * 8:
                break
        return generated, log_probs

    @torch.no_grad()
    def generate(self, prompt: str, max_new_tokens: int = 512, sample: bool = False,
                 temperature: float = 1.0) -> list[int]:
        self.eval()
        device = next(self.parameters()).device
        source = list(prompt.encode("utf-8")) + [BOS]
        tokens = torch.tensor([source], dtype=torch.long, device=device)
        _, state = self.core(self.embedding(tokens))
        current = tokens[:, -1:]
        generated: list[int] = []
        for _ in range(max_new_tokens):
            out, state = self.core(self.embedding(current), state)
            logits = self.output(self.norm(out[:, -1])) / max(temperature, 1e-4)
            if sample:
                token = torch.multinomial(torch.softmax(logits, dim=-1), 1)
            else:
                token = torch.argmax(logits, dim=-1, keepdim=True)
            value = int(token.item())
            generated.append(value)
            current = token + SYMBOL_BASE
            if len(generated) >= 9 and generated[-9:] == [3] + [0] * 8:
                break
        return generated
