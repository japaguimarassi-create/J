# OMNIA AI

OMNIA AI is a brain-inspired multimodal neural architecture foundation. This branch builds and validates the AI before adding the large questionnaire training curriculum.

## Architecture

- Target profile: 2,048 hidden dimensions and 16 transformer blocks.
- Compact profile for CPU smoke tests and mobile/cloud development.
- UTF-8 byte tokenizer as an untrained bootstrap tokenizer.
- Input adapters for image, audio, video, numeric and structured feature sequences.
- Causal self-attention, learned associative memory slots and residual feed-forward blocks.
- Multiple output heads: token logits, classification, scalar regression, action vectors and normalized embeddings.
- Checkpoint save/load and autoregressive generation.

This is a trainable neural model inspired by selected brain principles. It is not a literal reconstruction of 86 billion biological neurons and does not claim consciousness or human-level general intelligence.

## Install and test

```bash
python -m pip install -r requirements.txt
pytest -q
```

## Instantiate

```python
from omnia_ai import BrainConfig, OmniaBrain

model = OmniaBrain(BrainConfig.compact())
```

The full target profile is `BrainConfig()`. It is not the default smoke-test profile because it requires substantial accelerator memory.

## Training status

The 250-question curriculum and its variant generator are intentionally not part of this foundation. Training begins after the model interfaces are validated. External datasets must retain source, license, version and split metadata.
