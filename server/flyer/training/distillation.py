from __future__ import annotations

from dataclasses import dataclass
from typing import Protocol

import torch
import torch.nn.functional as F
from torch import Tensor, nn

from flyer.training.pipeline import validate_teacher_report


class TeacherAdapter(Protocol):
    def eval(self) -> object: ...
    def __call__(self, input_ids: Tensor, attention_mask: Tensor | None = None) -> Tensor: ...


@dataclass(frozen=True)
class DistillationConfig:
    temperature: float = 2.0
    soft_target_weight: float = 0.7
    hard_target_weight: float = 0.3
    max_gradient_norm: float = 1.0
    pad_token_id: int = 258

    def __post_init__(self) -> None:
        if self.temperature <= 0:
            raise ValueError("temperature must be positive")
        if self.soft_target_weight < 0 or self.hard_target_weight < 0:
            raise ValueError("loss weights cannot be negative")
        if self.soft_target_weight + self.hard_target_weight <= 0:
            raise ValueError("at least one loss weight must be positive")
        if self.max_gradient_norm <= 0:
            raise ValueError("max_gradient_norm must be positive")


def _extract_logits(output: object) -> Tensor:
    if isinstance(output, Tensor):
        return output
    if isinstance(output, dict) and isinstance(output.get("logits"), Tensor):
        return output["logits"]
    raise TypeError("model output must be logits tensor or dict containing logits")


def distillation_loss(
    student_logits: Tensor,
    teacher_logits: Tensor,
    input_ids: Tensor,
    attention_mask: Tensor | None = None,
    config: DistillationConfig = DistillationConfig(),
) -> tuple[Tensor, dict[str, Tensor]]:
    if student_logits.shape != teacher_logits.shape:
        raise ValueError("student and teacher logits must have identical shapes")
    if student_logits.ndim != 3 or input_ids.shape != student_logits.shape[:2]:
        raise ValueError("logits must be [batch, sequence, vocab] and input_ids [batch, sequence]")
    if input_ids.shape[1] < 2:
        raise ValueError("at least two tokens are required for causal language training")

    student_next = student_logits[:, :-1, :]
    teacher_next = teacher_logits[:, :-1, :]
    targets = input_ids[:, 1:]
    valid = targets.ne(config.pad_token_id)
    if attention_mask is not None:
        if attention_mask.shape != input_ids.shape:
            raise ValueError("attention_mask shape must match input_ids")
        valid = valid & attention_mask[:, 1:].bool() & attention_mask[:, :-1].bool()
    if not bool(valid.any()):
        raise ValueError("batch contains no valid next-token targets")

    temperature = config.temperature
    soft_terms = F.kl_div(
        F.log_softmax(student_next / temperature, dim=-1),
        F.softmax(teacher_next.detach() / temperature, dim=-1),
        reduction="none",
    ).sum(dim=-1) * (temperature ** 2)
    mask = valid.to(dtype=soft_terms.dtype)
    soft_loss = (soft_terms * mask).sum() / mask.sum()

    hard_terms = F.cross_entropy(
        student_next.reshape(-1, student_next.shape[-1]),
        targets.reshape(-1),
        ignore_index=config.pad_token_id,
        reduction="none",
    ).reshape_as(targets)
    hard_loss = (hard_terms * mask).sum() / mask.sum()

    total = (
        config.soft_target_weight * soft_loss
        + config.hard_target_weight * hard_loss
    ) / (config.soft_target_weight + config.hard_target_weight)
    return total, {"soft_loss": soft_loss.detach(), "hard_loss": hard_loss.detach()}


def train_morse_distillation_step(
    student: nn.Module,
    teacher: TeacherAdapter,
    batch: dict[str, Tensor],
    optimizer: torch.optim.Optimizer,
    config: DistillationConfig = DistillationConfig(),
) -> dict[str, float]:
    """Run one supervised distillation step only after the teacher artifact passes validation."""
    teacher_report = validate_teacher_report()
    if not teacher_report["valid"]:
        raise PermissionError(f"Morse-256 teacher gate is closed: {teacher_report['reason']}")

    input_ids = batch.get("input_ids")
    attention_mask = batch.get("attention_mask")
    if input_ids is None:
        raise ValueError("batch must include input_ids")

    student.train()
    teacher.eval()
    with torch.no_grad():
        teacher_output = teacher(input_ids, attention_mask=attention_mask)
        teacher_logits = _extract_logits(teacher_output)

    optimizer.zero_grad(set_to_none=True)
    student_output = student(input_ids, attention_mask=attention_mask)
    student_logits = _extract_logits(student_output)
    loss, components = distillation_loss(
        student_logits,
        teacher_logits,
        input_ids,
        attention_mask=attention_mask,
        config=config,
    )
    loss.backward()
    gradient_norm = torch.nn.utils.clip_grad_norm_(student.parameters(), config.max_gradient_norm)
    optimizer.step()

    return {
        "loss": float(loss.detach().cpu()),
        "soft_loss": float(components["soft_loss"].cpu()),
        "hard_loss": float(components["hard_loss"].cpu()),
        "gradient_norm": float(gradient_norm.detach().cpu()),
        "teacher_model_version": str(teacher_report["model_version"]),
    }
