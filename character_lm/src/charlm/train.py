import argparse
import json
import math
import os
from pathlib import Path
import random

import numpy as np
import torch

from .config import ModelConfig
from .model import CharacterTransformer


def read_config(path):
    with Path(path).open("r", encoding="utf-8") as source:
        config = ModelConfig(**json.load(source))
    config.validate()
    return config


def load_tokens(path):
    path = Path(path)
    if not path.is_file() or path.stat().st_size < 8:
        raise FileNotFoundError(f"Missing or empty token file: {path}")
    if path.stat().st_size % 4:
        raise ValueError(f"Token file is not aligned to uint32: {path}")
    return np.memmap(path, mode="r", dtype="<u4")


def get_batch(data, batch_size, seq_len, device):
    if len(data) <= seq_len + 1:
        raise ValueError(f"Dataset needs more than {seq_len + 1} codepoints.")
    starts = np.random.randint(0, len(data) - seq_len - 1, size=batch_size)
    x = np.stack([data[start : start + seq_len] for start in starts]).astype(np.int64)
    y = np.stack([data[start + 1 : start + seq_len + 1] for start in starts]).astype(np.int64)
    return (
        torch.from_numpy(x).to(device=device, non_blocking=True),
        torch.from_numpy(y).to(device=device, non_blocking=True),
    )


def learning_rate(step, base_lr, min_lr, warmup, total_steps):
    if step < warmup:
        return base_lr * (step + 1) / max(1, warmup)
    progress = min(1.0, (step - warmup) / max(1, total_steps - warmup))
    return min_lr + 0.5 * (base_lr - min_lr) * (1.0 + math.cos(math.pi * progress))


def save_checkpoint(path, model, optimizer, step, config, best_val):
    path = Path(path)
    path.parent.mkdir(parents=True, exist_ok=True)
    temporary = path.with_suffix(path.suffix + ".tmp")
    torch.save(
        {
            "model": model.state_dict(),
            "optimizer": optimizer.state_dict(),
            "step": step,
            "config": config.to_dict(),
            "best_val": best_val,
        },
        temporary,
    )
    os.replace(temporary, path)


@torch.no_grad()
def evaluate(model, data, batch_size, seq_len, device, batches=8, amp_dtype=None):
    if data is None or len(data) <= seq_len + 1:
        return None
    model.eval()
    values = []
    for _ in range(batches):
        x, y = get_batch(data, batch_size, seq_len, device)
        enabled = device.type == "cuda"
        with torch.autocast(device_type=device.type, dtype=amp_dtype, enabled=enabled):
            result = model(x, y)
        values.append(float(result["loss"].float().item()))
    model.train()
    return sum(values) / len(values)


def main():
    parser = argparse.ArgumentParser(description="Train the 2K x 6 character-level Transformer.")
    parser.add_argument("--config", default="configs/2k6.json")
    parser.add_argument("--data-dir", default="data")
    parser.add_argument("--save-dir", default="checkpoints")
    parser.add_argument("--seq-len", type=int, default=256)
    parser.add_argument("--batch-size", type=int, default=1)
    parser.add_argument("--grad-accum", type=int, default=8)
    parser.add_argument("--max-steps", type=int, default=1000)
    parser.add_argument("--save-every", type=int, default=100)
    parser.add_argument("--eval-every", type=int, default=100)
    parser.add_argument("--warmup-steps", type=int, default=100)
    parser.add_argument("--lr", type=float, default=3e-4)
    parser.add_argument("--min-lr", type=float, default=3e-5)
    parser.add_argument("--weight-decay", type=float, default=0.1)
    parser.add_argument("--grad-clip", type=float, default=1.0)
    parser.add_argument("--resume", choices=["auto", "none"], default="auto")
    parser.add_argument("--seed", type=int, default=42)
    args = parser.parse_args()

    if args.seq_len <= 0 or args.batch_size <= 0 or args.grad_accum <= 0 or args.max_steps <= 0:
        parser.error("Sequence length, batch size, accumulation and max steps must be positive.")

    random.seed(args.seed)
    np.random.seed(args.seed)
    torch.manual_seed(args.seed)
    if torch.cuda.is_available():
        torch.cuda.manual_seed_all(args.seed)
        torch.backends.cuda.matmul.allow_tf32 = True
    torch.set_float32_matmul_precision("high")

    config = read_config(args.config)
    if args.seq_len > config.max_seq_len:
        parser.error(f"--seq-len cannot exceed configured max_seq_len={config.max_seq_len}.")

    device = torch.device("cuda" if torch.cuda.is_available() else "cpu")
    if device.type == "cpu":
        print("WARNING: no CUDA GPU detected. The 2K x 6 model is not practical to train on CPU.")

    train_data = load_tokens(Path(args.data_dir) / "train.bin")
    val_path = Path(args.data_dir) / "val.bin"
    val_data = load_tokens(val_path) if val_path.exists() and val_path.stat().st_size >= 8 else None

    model = CharacterTransformer(config).to(device)
    optimizer = torch.optim.AdamW(
        model.parameters(),
        lr=args.lr,
        betas=(0.9, 0.95),
        weight_decay=args.weight_decay,
    )

    save_dir = Path(args.save_dir)
    save_dir.mkdir(parents=True, exist_ok=True)
    checkpoint_path = save_dir / "last.pt"
    step = 0
    best_val = float("inf")

    if args.resume == "auto" and checkpoint_path.is_file():
        checkpoint_data = torch.load(checkpoint_path, map_location=device, weights_only=False)
        if checkpoint_data.get("config") != config.to_dict():
            raise ValueError("Checkpoint configuration differs from the selected model config.")
        model.load_state_dict(checkpoint_data["model"])
        optimizer.load_state_dict(checkpoint_data["optimizer"])
        step = int(checkpoint_data.get("step", 0))
        best_val = float(checkpoint_data.get("best_val", best_val))
        print(f"Resumed from step {step}")

    amp_enabled = device.type == "cuda"
    amp_dtype = torch.bfloat16 if amp_enabled and torch.cuda.is_bf16_supported() else torch.float16
    scaler = torch.cuda.amp.GradScaler(enabled=amp_enabled and amp_dtype == torch.float16)

    print(f"Device: {device}")
    print(f"Parameters: {model.parameter_count():,}")
    print(f"Training codepoints: {len(train_data):,}; validation codepoints: {len(val_data) if val_data is not None else 0:,}")
    print(f"Sequence length: {args.seq_len}; micro-batch: {args.batch_size}; accumulation: {args.grad_accum}")

    metrics_path = save_dir / "metrics.jsonl"
    model.train()
    while step < args.max_steps:
        current_lr = learning_rate(step, args.lr, args.min_lr, args.warmup_steps, args.max_steps)
        for group in optimizer.param_groups:
            group["lr"] = current_lr
        optimizer.zero_grad(set_to_none=True)
        accumulated_loss = 0.0

        for _ in range(args.grad_accum):
            x, y = get_batch(train_data, args.batch_size, args.seq_len, device)
            with torch.autocast(device_type=device.type, dtype=amp_dtype, enabled=amp_enabled):
                result = model(x, y)
                loss = result["loss"] / args.grad_accum
            if scaler.is_enabled():
                scaler.scale(loss).backward()
            else:
                loss.backward()
            accumulated_loss += float(loss.detach().item())

        if scaler.is_enabled():
            scaler.unscale_(optimizer)
        torch.nn.utils.clip_grad_norm_(model.parameters(), args.grad_clip)
        if scaler.is_enabled():
            scaler.step(optimizer)
            scaler.update()
        else:
            optimizer.step()

        step += 1
        if step == 1 or step % 10 == 0:
            print(f"step={step} train_loss={accumulated_loss:.4f} lr={current_lr:.7g}")

        if args.eval_every and step % args.eval_every == 0:
            val_loss = evaluate(
                model,
                val_data,
                args.batch_size,
                args.seq_len,
                device,
                amp_dtype=amp_dtype,
            )
            record = {
                "step": step,
                "train_loss": accumulated_loss,
                "validation_loss": val_loss,
                "learning_rate": current_lr,
            }
            with metrics_path.open("a", encoding="utf-8") as output:
                output.write(json.dumps(record) + "\n")
            print(json.dumps(record))
            if val_loss is not None and val_loss < best_val:
                best_val = val_loss
                torch.save(
                    {"model": model.state_dict(), "config": config.to_dict(), "step": step},
                    save_dir / "best_weights.pt",
                )

        if step % args.save_every == 0:
            save_checkpoint(checkpoint_path, model, optimizer, step, config, best_val)
            print(f"Checkpoint saved: {checkpoint_path}")

    save_checkpoint(checkpoint_path, model, optimizer, step, config, best_val)
    torch.save(
        {"model": model.state_dict(), "config": config.to_dict(), "step": step},
        save_dir / "final_weights.pt",
    )
    print(f"Training stopped at step {step}. Final weights saved in {save_dir}")


if __name__ == "__main__":
    main()
