import json
from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "src"))

from charlm.config import ModelConfig
from charlm.model import CharacterTransformer


config_data = json.loads((ROOT / "configs" / "2k6.json").read_text(encoding="utf-8"))
model = CharacterTransformer(ModelConfig(**config_data))
count = model.parameter_count()
print(f"Parameters: {count:,}")
print(f"FP32 weights: {count * 4 / 1_000_000_000:.3f} GB")
print(f"BF16/FP16 weights: {count * 2 / 1_000_000_000:.3f} GB")
