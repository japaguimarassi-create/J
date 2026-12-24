from __future__ import annotations
import torch
from torch import nn

HIDDEN = 256
LAYERS = 64
HEADS = 8
FFN = 1024
CONTEXT = 256
VOCAB = 260

class AnimaCore(nn.Module):
    """Coordinator Transformer. Output heads are typed interfaces, not media generators."""
    def __init__(self):
        super().__init__()
        self.embedding = nn.Embedding(VOCAB, HIDDEN)
        self.position = nn.Embedding(CONTEXT, HIDDEN)
        layer = nn.TransformerEncoderLayer(
            d_model=HIDDEN, nhead=HEADS, dim_feedforward=FFN,
            dropout=0.1, activation="gelu", batch_first=True, norm_first=True
        )
        self.blocks = nn.TransformerEncoder(layer, num_layers=LAYERS, enable_nested_tensor=False)
        self.norm = nn.LayerNorm(HIDDEN)
        self.outputs = nn.ModuleDict({
            "text_tokens": nn.Linear(HIDDEN, VOCAB),
            "storyboard_tokens": nn.Linear(HIDDEN, VOCAB),
            "motion_commands": nn.Linear(HIDDEN, 128),
            "camera_commands": nn.Linear(HIDDEN, 64),
            "pixel_codes": nn.Linear(HIDDEN, 256),
            "voice_conditioning": nn.Linear(HIDDEN, 128),
            "audio_events": nn.Linear(HIDDEN, 96),
            "scene_embedding": nn.Linear(HIDDEN, 256),
        })

    def forward(self, token_ids: torch.Tensor) -> dict[str, torch.Tensor]:
        if token_ids.ndim != 2 or token_ids.shape[1] > CONTEXT:
            raise ValueError("token_ids must be [batch, sequence] with sequence <= 256")
        pos = torch.arange(token_ids.shape[1], device=token_ids.device)
        x = self.embedding(token_ids) + self.position(pos).unsqueeze(0)
        mask = torch.triu(torch.ones(x.shape[1], x.shape[1], device=x.device, dtype=torch.bool), diagonal=1)
        x = self.norm(self.blocks(x, mask=mask))
        return {name: head(x) for name, head in self.outputs.items()}

def count_parameters(model: nn.Module) -> int:
    return sum(p.numel() for p in model.parameters() if p.requires_grad)

if __name__ == "__main__":
    net = AnimaCore()
    print({"parameters": count_parameters(net), "hidden": HIDDEN, "layers": LAYERS, "heads": list(net.outputs)})
