"""Task-card validation for internal specialist workstreams."""
from __future__ import annotations
from dataclasses import dataclass

REQUIRED_ROLES = {
    "Coordinator", "Architect", "Researcher", "Analyst", "Implementer",
    "Debugger", "Red Team", "Optimizer", "Tester", "Auditor",
}

@dataclass(frozen=True)
class TaskCard:
    id: str
    role: str
    objective: str
    inputs: tuple[str, ...]
    constraints: tuple[str, ...]
    deliverable: str
    acceptance: str

    def validate(self) -> None:
        for field in ("id", "role", "objective", "deliverable", "acceptance"):
            if not getattr(self, field).strip():
                raise ValueError(f"TaskCard field '{field}' cannot be empty")
        if self.role not in REQUIRED_ROLES and not self.role.strip():
            raise ValueError("TaskCard role must be named")
