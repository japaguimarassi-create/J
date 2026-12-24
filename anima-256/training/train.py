from __future__ import annotations
import argparse, json
from pathlib import Path
import torch
from torch import nn
from model import AnimaCore, count_parameters, CONTEXT, VOCAB

ROOT = Path(__file__).resolve().parents[1]
DATA = ROOT / "datasets" / "seed.jsonl"

def load_rows(path: Path):
    rows = []
    for line_no, line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
        if not line.strip(): continue
        row = json.loads(line)
        if not isinstance(row.get("prompt"), str) or not isinstance(row.get("response"), str):
            raise ValueError(f"Invalid prompt/response at line {line_no}")
        rows.append(row)
    if len(rows) < 5: raise ValueError("At least five reviewed examples are required.")
    return rows

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--data", type=Path, default=DATA)
    parser.add_argument("--dry-run", action="store_true")
    parser.add_argument("--confirm-heavy", action="store_true")
    parser.add_argument("--epochs", type=int, default=1)
    args = parser.parse_args()
    rows = load_rows(args.data)
    model = AnimaCore()
    params = count_parameters(model)
    print(json.dumps({"examples": len(rows), "parameters": params, "dry_run": args.dry_run, "cuda": torch.cuda.is_available()}))
    if args.dry_run: return
    if not args.confirm_heavy: raise SystemExit("Training requires --confirm-heavy.")
    if not torch.cuda.is_available(): raise SystemExit("CUDA GPU required; no CPU fallback for this 64-layer model.")
    free_bytes, _ = torch.cuda.mem_get_info()
    if free_bytes < 8 * 1024**3: raise SystemExit("At least 8 GiB free CUDA memory is required.")
    raise SystemExit("Training dataset/objective is not yet implemented. This guard prevents a fake training run.")

if __name__ == "__main__": main()
