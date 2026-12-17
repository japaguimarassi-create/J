from __future__ import annotations

from typing import Any


SUPPORTED_LANGUAGE_CODES = frozenset({
    "en", "pt", "es", "fr", "de", "it", "nl", "af", "sw", "ar", "he", "fa",
    "tr", "ru", "uk", "pl", "cs", "sk", "hu", "ro", "bg", "el", "sv", "no",
    "da", "fi", "is", "et", "lv", "lt", "sr", "hr", "sl", "sq", "ca", "eu",
    "gl", "zh", "ja", "ko", "vi", "th", "id", "ms", "tl", "hi", "bn", "ur",
    "ta", "te", "mr", "gu", "pa", "ne", "si", "my", "km", "lo", "mn", "ka",
    "hy", "az", "uz", "kk"
})


def validate_multilingual_manifest(
    manifest: dict[str, Any],
    *,
    minimum_languages: int = 55,
    minimum_examples_per_language: int = 1000,
) -> dict[str, Any]:
    """Validate language coverage without claiming any corpus has been acquired."""
    if minimum_languages < 1 or minimum_languages > len(SUPPORTED_LANGUAGE_CODES):
        raise ValueError("minimum_languages is outside the supported range")
    if minimum_examples_per_language < 1:
        raise ValueError("minimum_examples_per_language must be positive")

    coverage = manifest.get("languages")
    if not isinstance(coverage, dict):
        return {"valid": False, "reason": "manifest.languages must be a language-to-example-count object"}

    accepted: dict[str, int] = {}
    rejected: dict[str, int] = {}
    for code, amount in coverage.items():
        if code not in SUPPORTED_LANGUAGE_CODES:
            continue
        if not isinstance(amount, int) or isinstance(amount, bool) or amount < 0:
            rejected[code] = 0
        elif amount < minimum_examples_per_language:
            rejected[code] = amount
        else:
            accepted[code] = amount

    valid = len(accepted) >= minimum_languages
    return {
        "valid": valid,
        "language_count": len(accepted),
        "required_language_count": minimum_languages,
        "example_count": sum(accepted.values()),
        "accepted": accepted,
        "rejected": rejected,
        "reason": "Language coverage passed." if valid else "Not enough languages meet the minimum example count."
    }
