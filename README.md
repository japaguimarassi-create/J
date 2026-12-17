# Flyer-AI

Flyer-AI is an independent, mobile-first AI project. This branch starts at the repository's main commit, while its committed file tree is dedicated to Flyer-AI.

## Initial implementation

- Responsive React + TypeScript interface for chat, games, training and neural architecture.
- FastAPI service contract for health, chat, game planning and training status.
- PyTorch foundation with a language-model path and optional sparse connectome message passing.
- Gated sequence: Morse distillation, binary representations, 55+ languages, then reinforcement learning in supported games.
- GitHub Actions workflows for web/backend validation and a debug Android APK.

This scaffold does not contain trained Flyer-AI weights, a validated Morse-256 teacher artifact, connectome data, or real game-control adapters. The API deliberately reports inference as not ready until those components are implemented and tested.

## Run

Requires Node.js 24+:
```bash
npm install
npm run dev
```

Requires Python 3.11+:
```bash
cd server
python -m venv .venv
. .venv/bin/activate
pip install -r requirements.txt
uvicorn flyer.main:app --reload
```

Set `VITE_API_URL` if the API is hosted separately.

## Training gate

Morse-256 must complete training and pass validation before Flyer-AI can import or distill from it. The gate requires:

- `MORSE256_TRAINING_STATUS=completed`
- `MORSE256_VALIDATION_REPORT` pointing to a JSON report with `status: "passed"`, a 64-character `report_sha256`, model version, evaluation metadata, and `checks.passed` > 0 with `checks.failed` = 0.
- `MORSE256_ARTIFACT_PATH` pointing to the actual teacher artifact. Its SHA-256 is recomputed and compared with the report.

The exact teacher adapter and recipe must be matched to the actual Morse-256 implementation and exported artifacts, not guessed. A valid report unlocks review; it does not automatically begin training.

Training stages are ordered and require evaluation artifacts: Morse → binary → 55+ languages → reinforcement learning in permitted game environments.

Game requests are parsed into plans. Real-time control requires platform-specific adapters and explicit user permission. This project will not bypass anti-cheat, access controls, or platform restrictions.
