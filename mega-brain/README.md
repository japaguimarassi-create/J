# Mega Brain — Portable Intelligence Workflow

Mega Brain is a portable, platform-adaptable operating protocol for the AI instance that activates it. Its specialist agents are **internal roles of that same AI**, not external bots or mandatory third-party models.

## What it does
- Strict activation and intensity parsing.
- Intensity continuity for direct follow-ups in the same conversation.
- Specialist-role orchestration and task decomposition.
- Research, implementation, red-team review, verification, and delivery gates.
- Native delegation only when the host actually exposes it.
- Claude, ChatGPT, and generic instruction adapters.
- Local conformance tests and CI.

## Capability boundary
A Skill is an instruction package, not a model upgrade. It cannot add compute, grant hidden tools, or force independent model instances. Agents are structured specialist passes performed by the activated AI. Genuine subagents may be used only when the host exposes delegation and it is actually invoked.

## Install
- **Claude:** install/upload `skills/mega-brain/` as a Skill. Its root must contain the full `SKILL.md`.
- **ChatGPT:** paste `adapters/chatgpt/MEGA_BRAIN_INSTRUCTIONS.md` into a supported custom GPT/project instruction surface. The file does not self-install.
- **Other assistants:** adapt `adapters/generic/MEGA_BRAIN_SYSTEM_PROMPT.md` to the host's actual tool surface.

## Validate
Python 3.10+, no third-party dependencies:
```bash
python -m unittest discover -s tests -v
python scripts/validate_package.py
```

## Activation
Activates: `Mega Brain 100%`, `Use Mega Brain ×500`, `Mega Brain no máximo`.
Does not activate: `Think carefully`, `Mega Brain` alone, incidental mentions.

## Contents
- `skills/mega-brain/SKILL.md`: canonical Claude Skill.
- `adapters/`: portable platform instructions.
- `spec/`: intensity, agent, and execution protocols.
- `scripts/` and `tests/`: deterministic validation.
- `.github/workflows/mega-brain-ci.yml`: continuous checks.

## Honest status
Tests validate deterministic package logic and structure, not hidden model reasoning or guaranteed compliance. See `docs/CAPABILITIES.md`.
