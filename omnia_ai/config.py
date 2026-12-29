from dataclasses import asdict, dataclass
from typing import Dict

@dataclass
class BrainConfig:
    vocab_size: int = 260
    max_sequence_length: int = 2048
    hidden_size: int = 2048
    num_layers: int = 16
    num_heads: int = 16
    intermediate_size: int = 8192
    memory_slots: int = 128
    num_classes: int = 1024
    action_size: int = 256
    dropout: float = 0.1
    modality_dims: Dict[str, int] | None = None

    def __post_init__(self):
        if self.hidden_size % self.num_heads:
            raise ValueError("hidden_size must be divisible by num_heads")
        if min(self.vocab_size, self.max_sequence_length, self.hidden_size,
               self.num_layers, self.num_heads, self.intermediate_size,
               self.memory_slots, self.num_classes, self.action_size) <= 0:
            raise ValueError("All dimensions must be positive")
        if not 0.0 <= self.dropout < 1.0:
            raise ValueError("dropout must be in [0, 1)")
        if self.modality_dims is None:
            self.modality_dims = {
                "image": 768, "audio": 768, "video": 1024,
                "numeric": 64, "structured": 256
            }

    def to_dict(self):
        return asdict(self)

    @classmethod
    def compact(cls):
        return cls(vocab_size=260, max_sequence_length=256, hidden_size=128,
                   num_layers=4, num_heads=4, intermediate_size=512,
                   memory_slots=16, num_classes=128, action_size=32,
                   dropout=0.0)
