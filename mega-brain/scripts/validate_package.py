#!/usr/bin/env python3
from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[1]
REQUIRED = [
    "skills/mega-brain/SKILL.md",
    "adapters/chatgpt/MEGA_BRAIN_INSTRUCTIONS.md",
    "adapters/generic/MEGA_BRAIN_SYSTEM_PROMPT.md",
    "spec/INTENSITY.md",
    "spec/AGENT_PROTOCOL.md",
    "spec/EXECUTION_PROTOCOL.md",
    "docs/CAPABILITIES.md",
]

def main() -> int:
    errors = []
    for rel in REQUIRED:
        path = ROOT / rel
        if not path.is_file():
            errors.append(f"Missing required file: {rel}")
        elif path.stat().st_size == 0:
            errors.append(f"Empty required file: {rel}")

    skill_path = ROOT / "skills/mega-brain/SKILL.md"
    if skill_path.is_file():
        content = skill_path.read_text(encoding="utf-8")
        if not content.startswith("---\nname: mega-brain\n"):
            errors.append("SKILL.md is missing valid YAML frontmatter.")
        for section in ("Activation gate", "Internal agent system", "Final quality gate"):
            if section not in content:
                errors.append(f"SKILL.md missing required section: {section}")
        if "independent model" not in content.lower():
            errors.append("SKILL.md must disclose independent-agent limitations.")

    if errors:
        print("\n".join(f"FAIL: {e}" for e in errors))
        return 1
    print(f"PASS: {len(REQUIRED)} required files and Skill invariants validated.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
