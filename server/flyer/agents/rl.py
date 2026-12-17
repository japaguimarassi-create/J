from __future__ import annotations

from dataclasses import dataclass
from typing import Any, Protocol


class GameAdapter(Protocol):
    def reset(self) -> Any: ...
    def step(self, action: Any) -> tuple[Any, float, bool, bool, dict[str, Any]]: ...
    def close(self) -> None: ...


class ActionPolicy(Protocol):
    def act(self, observation: Any) -> Any: ...


@dataclass
class Transition:
    observation: Any
    action: Any
    reward: float
    next_observation: Any
    terminated: bool
    truncated: bool


def collect_rollout(
    environment: GameAdapter,
    policy: ActionPolicy,
    *,
    user_approved: bool,
    max_steps: int = 2048,
) -> list[Transition]:
    """Collect bounded experience only from an explicitly approved environment."""
    if not user_approved:
        raise PermissionError("explicit user approval is required before controlling a game")
    if max_steps < 1 or max_steps > 100_000:
        raise ValueError("max_steps must be between 1 and 100000")

    transitions: list[Transition] = []
    observation = environment.reset()
    try:
        for _ in range(max_steps):
            action = policy.act(observation)
            next_observation, reward, terminated, truncated, _ = environment.step(action)
            transitions.append(
                Transition(
                    observation=observation,
                    action=action,
                    reward=float(reward),
                    next_observation=next_observation,
                    terminated=bool(terminated),
                    truncated=bool(truncated),
                )
            )
            observation = next_observation
            if terminated or truncated:
                break
    finally:
        environment.close()
    return transitions
