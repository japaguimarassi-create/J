# Flyer-AI

Flyer-AI is an independent, mobile-first AI project. This branch starts at the repository's main commit, while its committed file tree is dedicated to Flyer-AI.

## Initial implementation

- Responsive React + TypeScript interface for chat, games, training and neural architecture.
- FastAPI service contract for health, chat, game planning and training status.
- PyTorch foundation with a language-model path and optional sparse connectome message passing.
- Gated sequence: Morse distillation, binary representations, 55+ languages, then reinforcement learning in supported games.
- GitHub Actions workflow for a debug Android APK.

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

Morse-256 must complete training and pass validation before Flyer-AI can import or distill from it. A report must declare `status: "passed"`, include a 64-character SHA-256 artifact fingerprint, a model version, evaluation metadata, and zero failed checks. The exact teacher adapter and recipe must be matched to the actual Morse-256 implementation and exported artifacts, not guessed.

Training stages are ordered and require evaluation artifacts: Morse → binary → 55+ languages → reinforcement learning in permitted game environments.

Game requests are parsed into plans. Real-time control requires platform-specific adapters and explicit user permission. This project will not bypass anti-cheat, access controls, or platform restrictions.
