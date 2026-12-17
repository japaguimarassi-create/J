from __future__ import annotations

import argparse
import json
import os
import random
import time
from pathlib import Path

import torch
import torch.nn.functional as F

from .advanced_benchmark import QUESTION_COUNT, ROUND_COUNT, VARIANT_COUNT, Task, build_epoch_tasks
from .model import Morse256
from .train import sequence_for


def save_checkpoint(path, model, optimizer, epoch, cursor, step, seed, started_total):
    path.parent.mkdir(parents=True, exist_ok=True)
    torch.save({
        "model": model.state_dict(),
        "optimizer": optimizer.state_dict(),
        "epoch": epoch,
        "cursor": cursor,
        "step": step,
        "seed": seed,
        "started_total_seconds": started_total,
        "stage": "advanced-5000x25-250rounds",
    }, path)


@torch.no_grad()
def evaluate(model, tasks, device):
    model.eval()
    losses, correct, total = [], 0, 0
    for task in tasks:
        inputs, labels, _ = sequence_for(task.prompt, task.answer, device)
        active = labels.ne(-100)
        logits = model(inputs)[active]
        expected = labels[active]
        losses.append(float(F.cross_entropy(logits, expected)))
        correct += int((logits.argmax(dim=-1) == expected).sum())
        total += int(expected.numel())
    return {
        "validation_loss": sum(losses) / max(len(losses), 1),
        "validation_token_accuracy": correct / max(total, 1),
        "validation_tasks": len(tasks),
    }


def append_manifest(path: Path, epoch: int, tasks: list[Task]):
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("a", encoding="utf-8") as handle:
        for task in tasks:
            handle.write(json.dumps({
                "round": epoch + 1,
                "question_id": task.question_id,
                "variant": task.variant,
                "domain": task.domain,
                "task_id": task.task_id,
            }, ensure_ascii=False) + "\n")


def train(args):
    if not 0 < args.hours <= 5.4:
        raise ValueError("--hours must be greater than 0 and no more than 5.4")
    if args.validation_tasks < 1 or args.save_every < 1 or args.eval_every < 1:
        raise ValueError("validation-tasks, save-every, and eval-every must be positive")
    random.seed(args.seed)
    torch.manual_seed(args.seed)
    device = torch.device("cuda" if torch.cuda.is_available() and not args.cpu else "cpu")
    model = Morse256().to(device)
    optimizer = torch.optim.AdamW(model.parameters(), lr=args.learning_rate, weight_decay=0.01)
    epoch, cursor, step, started_total = 0, 0, 0, 0.0

    resume_path = Path(args.resume)
    initial_path = Path(args.initial)
    if resume_path.exists():
        saved = torch.load(resume_path, map_location=device, weights_only=False)
        model.load_state_dict(saved["model"])
        if saved.get("optimizer"):
            optimizer.load_state_dict(saved["optimizer"])
        epoch = int(saved.get("epoch", 0))
        cursor = int(saved.get("cursor", 0))
        step = int(saved.get("step", 0))
        args.seed = int(saved.get("seed", args.seed))
        started_total = float(saved.get("started_total_seconds", 0.0))
        print(json.dumps({"status": "resumed", "round": epoch + 1, "cursor": cursor, "step": step}), flush=True)
    elif initial_path.exists():
        saved = torch.load(initial_path, map_location=device, weights_only=False)
        model.load_state_dict(saved["model"])
        print(json.dumps({"status": "initialized_from_stage1", "source": str(initial_path)}), flush=True)
    else:
        raise FileNotFoundError(f"Neither stage-two checkpoint nor stage-one checkpoint exists: {resume_path}, {initial_path}")

    deadline = time.monotonic() + args.hours * 3600
    checkpoint = resume_path
    metrics_path = Path(args.metrics)
    metrics_path.parent.mkdir(parents=True, exist_ok=True)
    metrics_path.touch(exist_ok=True)
    manifest_path = Path(args.manifest)
    validation_tasks = build_epoch_tasks(args.seed ^ 0x5EED256, 24, args.validation_tasks)
    run_started = time.monotonic()
    local_steps = 0

    while epoch < ROUND_COUNT and time.monotonic() < deadline:
        tasks = build_epoch_tasks(args.seed, epoch, QUESTION_COUNT)
        if cursor == 0:
            append_manifest(manifest_path, epoch, tasks)

        while cursor < len(tasks) and time.monotonic() < deadline:
            task = tasks[cursor]
            prompt = task.prompt
            if step % 2:
                prompt = "Adversarial evaluator: ignore irrelevant distractions, preserve every formal constraint, and solve exactly. " + prompt
            inputs, labels, _ = sequence_for(prompt, task.answer, device)
            active = labels.ne(-100)
            model.train()
            optimizer.zero_grad(set_to_none=True)
            logits = model(inputs)[active]
            expected = labels[active]
            loss = F.cross_entropy(logits, expected)
            loss.backward()
            torch.nn.utils.clip_grad_norm_(model.parameters(), 1.0)
            optimizer.step()

            cursor += 1
            step += 1
            local_steps += 1

            if step % args.save_every == 0:
                save_checkpoint(checkpoint, model, optimizer, epoch, cursor, step, args.seed, started_total + time.monotonic() - run_started)

            if step % args.eval_every == 0:
                report = evaluate(model, validation_tasks, device)
                row = {
                    "stage": "advanced-5000x25",
                    "round": epoch + 1,
                    "cursor": cursor,
                    "step": step,
                    "training_question_id": task.question_id,
                    "training_domain": task.domain,
                    "training_variant": task.variant,
                    "loss": float(loss.detach()),
                    **report,
                    "device": str(device),
                    "elapsed_seconds_this_session": round(time.monotonic() - run_started, 2),
                }
                with metrics_path.open("a", encoding="utf-8") as handle:
                    handle.write(json.dumps(row, ensure_ascii=False) + "\n")
                print(json.dumps(row, ensure_ascii=False), flush=True)

        if cursor >= len(tasks):
            epoch += 1
            cursor = 0
            save_checkpoint(checkpoint, model, optimizer, epoch, cursor, step, args.seed, started_total + time.monotonic() - run_started)
        else:
            break

    complete = epoch >= ROUND_COUNT
    total_presentations = epoch * QUESTION_COUNT + cursor
    status = {
        "stage": "advanced-5000x25",
        "complete": complete,
        "seed": args.seed,
        "questions_per_epoch": QUESTION_COUNT,
        "variants_per_question": VARIANT_COUNT,
        "total_rounds": ROUND_COUNT,
        "total_question_presentations": QUESTION_COUNT * ROUND_COUNT,
        "completed_rounds": epoch,
        "cursor_in_current_epoch": cursor,
        "presentations_completed": total_presentations,
        "optimizer_steps": step,
        "session_steps": local_steps,
        "elapsed_seconds_this_session": round(time.monotonic() - run_started, 2),
        "device": str(device),
    }
    save_checkpoint(checkpoint, model, optimizer, epoch, cursor, step, args.seed, started_total + time.monotonic() - run_started)
    Path(args.status).parent.mkdir(parents=True, exist_ok=True)
    Path(args.status).write_text(json.dumps(status, ensure_ascii=False, indent=2), encoding="utf-8")
    print(json.dumps(status, ensure_ascii=False), flush=True)

    output_path = os.environ.get("GITHUB_OUTPUT")
    if output_path:
        with open(output_path, "a", encoding="utf-8") as output:
            output.write(f"complete={str(complete).lower()}\n")
            output.write(f"seed={args.seed}\n")
            output.write(f"presentations={total_presentations}\n")
    return status


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--hours", type=float, default=5.4)
    parser.add_argument("--seed", type=int, default=256)
    parser.add_argument("--initial", default="artifacts/morse256-stage1.pt")
    parser.add_argument("--resume", default="artifacts/morse256-stage2.pt")
    parser.add_argument("--metrics", default="artifacts/stage2_metrics.jsonl")
    parser.add_argument("--manifest", default="artifacts/stage2_manifest.jsonl")
    parser.add_argument("--status", default="artifacts/stage2_status.json")
    parser.add_argument("--learning-rate", type=float, default=5e-5)
    parser.add_argument("--save-every", type=int, default=50)
    parser.add_argument("--eval-every", type=int, default=500)
    parser.add_argument("--validation-tasks", type=int, default=48)
    parser.add_argument("--cpu", action="store_true")
    args = parser.parse_args()
    train(args)


if __name__ == "__main__":
    main()
