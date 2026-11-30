import argparse
import json
import math
import random
from pathlib import Path

import numpy as np
import torch

from model import ForgeCodeModel, ForgeConfig


def load_config(path: Path) -> ForgeConfig:
    data = json.loads(path.read_text(encoding="utf-8"))
    allowed = {key: data[key] for key in ForgeConfig.__dataclass_fields__ if key in data}
    return ForgeConfig(**allowed)


def batch_from_memmap(data: np.memmap, batch_size: int, sequence_length: int, device: torch.device):
    starts = np.random.randint(0, len(data) - sequence_length - 1, size=batch_size)
    x = np.stack([data[start : start + sequence_length] for start in starts]).astype(np.int64)
    y = np.stack([data[start + 1 : start + sequence_length + 1] for start in starts]).astype(np.int64)
    return torch.from_numpy(x).to(device), torch.from_numpy(y).to(device)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--config", type=Path, default=Path("config.json"))
    parser.add_argument("--data", type=Path, default=Path("data"))
    parser.add_argument("--output", type=Path, default=Path("checkpoints"))
    parser.add_argument("--steps", type=int, default=10000)
    parser.add_argument("--batch-size", type=int, default=1)
    parser.add_argument("--sequence-length", type=int, default=1024)
    parser.add_argument("--learning-rate", type=float, default=1e-4)
    parser.add_argument("--warmup-steps", type=int, default=500)
    parser.add_argument("--gradient-accumulation", type=int, default=16)
    parser.add_argument("--save-every", type=int, default=500)
    parser.add_argument("--seed", type=int, default=42)
    parser.add_argument("--allow-cpu", action="store_true")
    args = parser.parse_args()

    if not torch.cuda.is_available() and not args.allow_cpu:
        raise SystemExit("This 256-layer model requires a CUDA GPU for practical training. Use --allow-cpu only for tiny test configs.")
    if not (args.data / "train.bin").exists() or not (args.data / "valid.bin").exists():
        raise SystemExit("Run prepare_data.py first to create train.bin and valid.bin.")

    random.seed(args.seed)
    np.random.seed(args.seed)
    torch.manual_seed(args.seed)
    if torch.cuda.is_available():
        torch.cuda.manual_seed_all(args.seed)
        torch.backends.cuda.matmul.allow_tf32 = True

    device = torch.device("cuda" if torch.cuda.is_available() else "cpu")
    config_path = args.data / "model_config.json"
    config = load_config(config_path if config_path.exists() else args.config)
    if args.sequence_length > config.max_sequence_length:
        raise SystemExit("sequence-length exceeds max_sequence_length in config.")

    train_data = np.memmap(args.data / "train.bin", dtype=np.uint16, mode="r")
    valid_data = np.memmap(args.data / "valid.bin", dtype=np.uint16, mode="r")
    if len(train_data) <= args.sequence_length + 1 or len(valid_data) <= args.sequence_length + 1:
        raise SystemExit("Training and validation files must each contain more tokens than sequence-length + 1.")

    model = ForgeCodeModel(config).to(device)
    optimizer = torch.optim.AdamW(model.parameters(), lr=args.learning_rate, betas=(0.9, 0.95), weight_decay=0.1, eps=1e-8)
    args.output.mkdir(parents=True, exist_ok=True)
    use_bf16 = device.type == "cuda" and torch.cuda.is_bf16_supported()
    scaler = torch.amp.GradScaler("cuda", enabled=device.type == "cuda" and not use_bf16)
    model.train()
    optimizer.zero_grad(set_to_none=True)

    for step in range(1, args.steps + 1):
        warmup = min(1.0, step / max(1, args.warmup_steps))
        cosine = 0.5 * (1.0 + math.cos(math.pi * max(0, step - args.warmup_steps) / max(1, args.steps - args.warmup_steps)))
        learning_rate = args.learning_rate * warmup * cosine
        for group in optimizer.param_groups:
            group["lr"] = learning_rate

        input_ids, labels = batch_from_memmap(train_data, args.batch_size, args.sequence_length, device)
        autocast_dtype = torch.bfloat16 if use_bf16 else torch.float16
        with torch.autocast(device_type=device.type, dtype=autocast_dtype, enabled=device.type == "cuda"):
            result = model(input_ids, labels)
            loss = result["loss"] / args.gradient_accumulation
        if scaler.is_enabled():
            scaler.scale(loss).backward()
        else:
            loss.backward()

        if step % args.gradient_accumulation == 0:
            if scaler.is_enabled():
                scaler.unscale_(optimizer)
            torch.nn.utils.clip_grad_norm_(model.parameters(), 1.0)
            if scaler.is_enabled():
                scaler.step(optimizer)
                scaler.update()
            else:
                optimizer.step()
            optimizer.zero_grad(set_to_none=True)

        if step % 10 == 0:
            print(json.dumps({"step": step, "loss": round(float(loss.detach()) * args.gradient_accumulation, 5), "lr": learning_rate, "device": str(device)}), flush=True)

        if step % args.save_every == 0 or step == args.steps:
            checkpoint_path = args.output / f"step-{step}.pt"
            torch.save({"step": step, "model": model.state_dict(), "config": config.__dict__}, checkpoint_path)
            model.eval()
            validation_losses = []
            with torch.no_grad(), torch.autocast(device_type=device.type, dtype=autocast_dtype, enabled=device.type == "cuda"):
                for _ in range(4):
                    validation_x, validation_y = batch_from_memmap(valid_data, 1, args.sequence_length, device)
                    validation_losses.append(float(model(validation_x, validation_y)["loss"].item()))
            model.train()
            print(json.dumps({"validation_loss": sum(validation_losses) / len(validation_losses), "checkpoint": str(checkpoint_path)}), flush=True)


if __name__ == "__main__":
    main()
