from __future__ import annotations

import torch
import torch.nn.functional as F
from torch import Tensor, nn


def train_causal_sequence_step(
    model: nn.Module,
    batch: dict[str, Tensor],
    optimizer: torch.optim.Optimizer,
    *,
    pad_token_id: int = 258,
    max_gradient_norm: float = 1.0,
) -> dict[str, float]:
    """Supervised next-token update used by binary and multilingual stages."""
    input_ids = batch.get("input_ids")
    if input_ids is None or input_ids.ndim != 2 or input_ids.shape[1] < 2:
        raise ValueError("batch input_ids must have shape [batch, sequence>=2]")
    if max_gradient_norm <= 0:
        raise ValueError("max_gradient_norm must be positive")

    attention_mask = batch.get("attention_mask")
    if attention_mask is not None and attention_mask.shape != input_ids.shape:
        raise ValueError("attention_mask shape must match input_ids")

    model.train()
    optimizer.zero_grad(set_to_none=True)
    output = model(
        input_ids,
        graph_context=batch.get("graph_context"),
        attention_mask=attention_mask,
    )
    logits = output.get("logits") if isinstance(output, dict) else None
    if not isinstance(logits, Tensor) or logits.ndim != 3:
        raise TypeError("model must return a logits tensor with shape [batch, sequence, vocab]")

    predictions = logits[:, :-1, :]
    targets = input_ids[:, 1:]
    valid = targets.ne(pad_token_id)
    if attention_mask is not None:
        valid = valid & attention_mask[:, :-1].bool() & attention_mask[:, 1:].bool()
    if not bool(valid.any()):
        raise ValueError("batch contains no valid next-token targets")

    token_losses = F.cross_entropy(
        predictions.reshape(-1, predictions.shape[-1]),
        targets.reshape(-1),
        ignore_index=pad_token_id,
        reduction="none",
    ).reshape_as(targets)
    mask = valid.to(dtype=token_losses.dtype)
    loss = (token_losses * mask).sum() / mask.sum()
    loss.backward()
    gradient_norm = torch.nn.utils.clip_grad_norm_(model.parameters(), max_gradient_norm)
    optimizer.step()
    return {
        "loss": float(loss.detach().cpu()),
        "gradient_norm": float(gradient_norm.detach().cpu()),
        "tokens": int(mask.sum().item()),
    }
