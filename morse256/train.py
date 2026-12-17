from __future__ import annotations

import argparse
import json
import random
import time
from pathlib import Path

import torch
import torch.nn.functional as F

from .benchmark import adversarial_prompt, build_tasks
from .codec import BOS, SYMBOL_BASE, encode
from .model import Morse256


def sequence_for(prompt: str, answer: str, device: torch.device):
    source = list(prompt.encode("utf-8"))
    target = encode(answer)
    inputs = source + [BOS] + [SYMBOL_BASE + token for token in target[:-1]]
    labels = [-100] * len(source) + target
    return (torch.tensor([inputs], dtype=torch.long, device=device),
            torch.tensor([labels], dtype=torch.long, device=device), target)


def similarity(left: list[int], right: list[int]) -> float:
    if not left and not right:
        return 1.0
    previous = list(range(len(right) + 1))
    for i, a in enumerate(left, 1):
        current = [i]
        for j, b in enumerate(right, 1):
            current.append(min(current[-1] + 1, previous[j] + 1,
                               previous[j - 1] + (a != b)))
        previous = current
    return 1.0 - previous[-1] / max(len(left), len(right), 1)


def train(args):
    random.seed(args.seed)
    torch.manual_seed(args.seed)
    device = torch.device("cuda" if torch.cuda.is_available() and not args.cpu else "cpu")
    model = Morse256().to(device)
    optimizer = torch.optim.AdamW(model.parameters(), lr=args.learning_rate, weight_decay=0.01)
    tasks = build_tasks(args.seed)
    baseline = 0.0
    step = 0
    started = time.monotonic()
    deadline = started + args.hours * 3600 if args.hours > 0 else float("inf")
    checkpoint = Path(args.output)
    checkpoint.parent.mkdir(parents=True, exist_ok=True)
    metrics_path = Path(args.metrics)
    metrics_path.parent.mkdir(parents=True, exist_ok=True)
    metrics = []

    while time.monotonic() < deadline and step < args.max_steps:
        random.shuffle(tasks)
        for task in tasks:
            if time.monotonic() >= deadline or step >= args.max_steps:
                break
            adversarial = step % 2 == 1
            prompt = adversarial_prompt(task.prompt, step) if adversarial else task.prompt
            inputs, labels, target = sequence_for(prompt, task.answer, device)
            model.train()
            optimizer.zero_grad(set_to_none=True)
            logits = model(inputs)
            active = labels.ne(-100)
            selected_logits = logits[active]
            selected_labels = labels[active]
            supervised_loss = F.cross_entropy(selected_logits, selected_labels)
            policy_loss = torch.zeros((), device=device)
            reward = float((selected_logits.detach().argmax(dim=-1) == selected_labels).float().mean())

            if step % args.policy_every == 0:
                sampled, log_probs = model.sample(
                    prompt,
                    max_new_tokens=min(max(len(target) + 8, 32), args.max_sample_tokens),
                    temperature=args.temperature,
                )
                reward = similarity(sampled, target)
                advantage = max(-1.0, min(1.0, reward - baseline))
                baseline = 0.98 * baseline + 0.02 * reward
                if log_probs:
                    policy_loss = -advantage * torch.stack(log_probs).sum() / len(log_probs)

            loss = supervised_loss + args.policy_weight * policy_loss
            loss.backward()
            torch.nn.utils.clip_grad_norm_(model.parameters(), 1.0)
            optimizer.step()
            step += 1

            if step % args.log_every == 0:
                row = {
                    "step": step,
                    "loss": float(loss.detach()),
                    "supervised_loss": float(supervised_loss.detach()),
                    "policy_loss": float(policy_loss.detach()),
                    "reward": reward,
                    "baseline": baseline,
                    "adversarial": adversarial,
                    "family": task.family,
                    "device": str(device),
                    "elapsed_seconds": round(time.monotonic() - started, 2),
                }
                metrics.append(row)
                print(json.dumps(row), flush=True)
                torch.save({"model": model.state_dict(), "step": step, "config": vars(args)}, checkpoint)
                metrics_path.write_text(
                    "\n".join(json.dumps(item) for item in metrics) + "\n", encoding="utf-8"
                )

    torch.save({"model": model.state_dict(), "step": step, "config": vars(args)}, checkpoint)
    metrics_path.write_text(
        "\n".join(json.dumps(item) for item in metrics) + ("\n" if metrics else ""), encoding="utf-8"
    )
    print(json.dumps({
        "status": "completed",
        "steps": step,
        "checkpoint": str(checkpoint),
        "elapsed_seconds": round(time.monotonic() - started, 2),
    }), flush=True)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--hours", type=float, default=0.25)
    parser.add_argument("--max-steps", type=int, default=1000000)
    parser.add_argument("--learning-rate", type=float, default=1e-4)
    parser.add_argument("--seed", type=int, default=256)
    parser.add_argument("--output", default="artifacts/morse256.pt")
    parser.add_argument("--metrics", default="artifacts/metrics.jsonl")
    parser.add_argument("--log-every", type=int, default=10)
    parser.add_argument("--policy-every", type=int, default=4)
    parser.add_argument("--policy-weight", type=float, default=0.02)
    parser.add_argument("--temperature", type=float, default=1.0)
    parser.add_argument("--max-sample-tokens", type=int, default=256)
    parser.add_argument("--cpu", action="store_true")
    train(parser.parse_args())


if __name__ == "__main__":
    main()
