from __future__ import annotations

from dataclasses import dataclass

import torch
import torch.nn.functional as F
from torch import Tensor, nn
from torch.distributions import Categorical


@dataclass(frozen=True)
class PPOConfig:
    clip_range: float = 0.2
    value_coefficient: float = 0.5
    entropy_coefficient: float = 0.01
    max_gradient_norm: float = 0.5

    def __post_init__(self) -> None:
        if not 0 < self.clip_range < 1:
            raise ValueError("clip_range must be between 0 and 1")
        if self.value_coefficient < 0 or self.entropy_coefficient < 0:
            raise ValueError("loss coefficients cannot be negative")
        if self.max_gradient_norm <= 0:
            raise ValueError("max_gradient_norm must be positive")


def clipped_ppo_loss(
    action_logits: Tensor,
    actions: Tensor,
    old_log_probabilities: Tensor,
    advantages: Tensor,
    state_values: Tensor,
    returns: Tensor,
    config: PPOConfig = PPOConfig(),
) -> tuple[Tensor, dict[str, Tensor]]:
    batch_size = action_logits.shape[0]
    expected = (batch_size,)
    if action_logits.ndim != 2:
        raise ValueError("action_logits must have shape [batch, action_count]")
    for name, tensor in (
        ("actions", actions),
        ("old_log_probabilities", old_log_probabilities),
        ("advantages", advantages),
        ("state_values", state_values),
        ("returns", returns),
    ):
        if tensor.shape != expected:
            raise ValueError(f"{name} must have shape {expected}")
    if batch_size == 0:
        raise ValueError("PPO batch cannot be empty")

    distribution = Categorical(logits=action_logits)
    new_log_probabilities = distribution.log_prob(actions.long())
    ratio = torch.exp(new_log_probabilities - old_log_probabilities.detach())
    unclipped = ratio * advantages.detach()
    clipped = torch.clamp(
        ratio,
        1.0 - config.clip_range,
        1.0 + config.clip_range,
    ) * advantages.detach()
    policy_loss = -torch.minimum(unclipped, clipped).mean()
    value_loss = F.mse_loss(state_values, returns.detach())
    entropy = distribution.entropy().mean()
    total_loss = (
        policy_loss
        + config.value_coefficient * value_loss
        - config.entropy_coefficient * entropy
    )
    return total_loss, {
        "policy_loss": policy_loss.detach(),
        "value_loss": value_loss.detach(),
        "entropy": entropy.detach(),
        "approx_kl": (old_log_probabilities.detach() - new_log_probabilities).mean().detach(),
    }


def ppo_update_step(
    model: nn.Module,
    batch: dict[str, Tensor],
    optimizer: torch.optim.Optimizer,
    config: PPOConfig = PPOConfig(),
) -> dict[str, float]:
    required = ("input_ids", "actions", "old_log_probabilities", "advantages", "returns")
    missing = [key for key in required if key not in batch]
    if missing:
        raise ValueError(f"missing PPO batch fields: {', '.join(missing)}")

    model.train()
    optimizer.zero_grad(set_to_none=True)
    output = model(
        batch["input_ids"],
        graph_context=batch.get("graph_context"),
        attention_mask=batch.get("attention_mask"),
    )
    if "action_logits" not in output or "state_values" not in output:
        raise TypeError("PPO model must provide action_logits and state_values")
    loss, parts = clipped_ppo_loss(
        output["action_logits"],
        batch["actions"],
        batch["old_log_probabilities"],
        batch["advantages"],
        output["state_values"],
        batch["returns"],
        config,
    )
    loss.backward()
    gradient_norm = torch.nn.utils.clip_grad_norm_(model.parameters(), config.max_gradient_norm)
    optimizer.step()
    return {
        "loss": float(loss.detach().cpu()),
        "policy_loss": float(parts["policy_loss"].cpu()),
        "value_loss": float(parts["value_loss"].cpu()),
        "entropy": float(parts["entropy"].cpu()),
        "approx_kl": float(parts["approx_kl"].cpu()),
        "gradient_norm": float(gradient_norm.detach().cpu()),
    }
