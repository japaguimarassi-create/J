"""Intensity tier mapping; deliberately does not claim additional compute."""
from __future__ import annotations
from dataclasses import dataclass
import math

@dataclass(frozen=True)
class IntensityTier:
    name: str
    minimum: float
    maximum: float | None
    required_checks: tuple[str, ...]

TIERS = (
    IntensityTier("precision", 0, 100, ("objective", "requirements", "consistency")),
    IntensityTier("advanced", 100, 200, ("assumptions", "dependencies", "alternatives", "edge_cases")),
    IntensityTier("deep", 200, 300, ("decomposition", "root_causes", "interactions", "red_team")),
    IntensityTier("extreme", 300, 500, ("first_principles", "acceptance_criteria", "failure_modes", "scalability")),
    IntensityTier("maximum_practical", 500, 1000, ("independent_passes", "cascading_failures", "fallbacks", "completeness_audit")),
    IntensityTier("extreme_escalation", 1000, None, ("impact_prioritization", "uncertainty_resolution", "diminishing_returns_stop")),
)

def tier_for(value: str | float) -> IntensityTier:
    if isinstance(value, str):
        normalized = value.strip().upper().replace("×", "X")
        if normalized in {"MAXIMUM", "MAX", "NO MAXIMO", "NO MÁXIMO"}:
            return TIERS[-1]
        normalized = normalized.removesuffix("%").removesuffix("X").strip()
        number = float(normalized.replace(",", "."))
    else:
        number = float(value)
    if not math.isfinite(number) or number < 0:
        raise ValueError("Intensity must be a finite non-negative number")
    for tier in TIERS:
        if number <= tier.maximum if tier.maximum is not None else True:
            return tier
    return TIERS[-1]
