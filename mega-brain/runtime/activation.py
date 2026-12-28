"""Reference activation parser. The host AI still owns conversational state."""
from __future__ import annotations
import re

_MAXIMUM = re.compile(r"\\b(no máximo|no maximo|maximum|absolute maximum|at its maximum|no limite)\\b", re.I)
_PATTERNS = (
    re.compile(r"mega\\s+brain\\s*(?:at\\s*)?(\\d+(?:[.,]\\d+)?\\s*%)", re.I),
    re.compile(r"(\\d+(?:[.,]\\d+)?\\s*%)\\s*mega\\s+brain", re.I),
    re.compile(r"mega\\s+brain\\s*(?:×|x)\\s*(\\d+(?:[.,]\\d+)?)", re.I),
    re.compile(r"(\\d+(?:[.,]\\d+)?)\\s*(?:×|x)\\s*mega\\s+brain", re.I),
    re.compile(r"mega\\s+brain\\s+(\\d+(?:[.,]\\d+)?)", re.I),
)

def parse_activation(message: str) -> str | None:
    """Return normalized intensity when explicit activation syntax is present."""
    if not isinstance(message, str) or "mega brain" not in message.casefold():
        return None
    if _MAXIMUM.search(message):
        return "MAXIMUM"
    for pattern in _PATTERNS:
        match = pattern.search(message)
        if match:
            value = match.group(1).replace(",", ".").replace(" ", "")
            return value
    return None
