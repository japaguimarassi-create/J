from dataclasses import asdict, dataclass


@dataclass
class ModelConfig:
    d_model: int = 2048
    n_layers: int = 6
    n_heads: int = 16
    ffn_multiplier: int = 4
    max_seq_len: int = 2048
    dropout: float = 0.05
    gradient_checkpointing: bool = True

    def validate(self):
        if self.d_model <= 0 or self.n_layers <= 0 or self.n_heads <= 0:
            raise ValueError("Model dimensions must be positive.")
        if self.d_model % self.n_heads != 0:
            raise ValueError("d_model must be divisible by n_heads.")
        if self.max_seq_len <= 0 or self.ffn_multiplier <= 0:
            raise ValueError("Sequence length and FFN multiplier must be positive.")
        if not 0.0 <= self.dropout < 1.0:
            raise ValueError("dropout must be in [0, 1).")
        if self.d_model // self.n_heads % 2:
            raise ValueError("Head dimension must be even.")

    def to_dict(self):
        return asdict(self)
