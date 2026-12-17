from __future__ import annotations

from dataclasses import dataclass
from typing import Any, Callable

from flyer.security.permissions import PermissionManager


@dataclass(frozen=True)
class ToolSpec:
    name: str
    scope: str
    handler: Callable[[dict[str, Any]], Any]
    description: str


class ToolRegistry:
    """Explicitly registered tools; every execution requires a scoped grant."""

    def __init__(self, permissions: PermissionManager) -> None:
        self.permissions = permissions
        self._tools: dict[str, ToolSpec] = {}

    def register(self, spec: ToolSpec) -> None:
        if not spec.name or spec.name in self._tools:
            raise ValueError("tool name must be unique and non-empty")
        self._tools[spec.name] = spec

    def describe(self) -> list[dict[str, str]]:
        return [
            {"name": item.name, "scope": item.scope, "description": item.description}
            for item in self._tools.values()
        ]

    def execute(self, name: str, arguments: dict[str, Any], permission_token: str) -> Any:
        spec = self._tools.get(name)
        if spec is None:
            raise KeyError(f"unknown tool: {name}")
        self.permissions.require(spec.scope, permission_token)
        return spec.handler(arguments)
