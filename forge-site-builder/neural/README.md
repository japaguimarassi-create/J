# FORGE Neural Core

## Scope

A 256-block decoder-only Transformer architecture with deterministic, depth-scaled initialization. This is an experimental neural-network core, not a trained programming model and not the active website generator. FORGE continues to use its configured Gemini endpoint to create sites.

No optimizer, dataset training run, learned checkpoint, or claim of programming knowledge is included. Changing initialization values can improve numerical stability, but cannot teach programming syntax, semantics, frameworks, or natural language. Untrained logits are not useful code completions.

## Architecture

- 256 decoder blocks, each with hidden width 512.
- 8 query heads and 4 key/value heads (grouped-query attention).
- 64 dimensions per attention head.
- 1,024-unit GELU feed-forward network per block.
- Pre-LayerNorm residual blocks.
- Q/K RMSNorm and rotary positional embeddings (RoPE).
- Causal scaled dot-product attention.
- Shared token embedding and output projection.
- 16,384 token IDs and a 4,096-token context.
- Deterministic initialization seed 2026.

## Initialization

Embedding, Q/K/V, and feed-forward input matrices use a zero-mean normal distribution with standard deviation 0.02.

Attention output and feed-forward output matrices use 0.02 / sqrt(2 × 256), approximately 0.0008838835. Normalization scales start at 1; normalization biases start at 0. Initialization runs in a forked RNG context so it does not modify the caller's global random state. The output projection is tied to the input embedding matrix.

The residual-output scaling keeps each block close to an identity transformation at initialization. Pre-normalization protects the residual stream from repeated post-normalization rescaling. Grouped-query attention reduces key/value projection parameters while retaining eight query heads.

## Input and output

Input: integer token IDs with shape [batch, sequence], where each ID is in [0, 16383].

Output: logits with shape [batch, sequence, 16384]. Every output position scores the next-token vocabulary. This is a language-model interface, not a direct HTML/CSS/JavaScript compiler.

## Parameter count and memory

The configured architecture has exactly 478,708,736 parameters:

- FP32 weights: 1.78 GiB.
- FP16/BF16 weights: 0.89 GiB.
- Runtime memory is larger due to activations, temporary attention tensors, and framework overhead.

The full 256 × 512 model is not practical to run in a Vercel Serverless Function or on a low-memory phone. The web app uses Gemini for code generation; this experimental core remains separate.

## Validation

Run:

    python -m pip install torch
    python test_model.py

The test suite checks forward shape and finite logits, next-token loss shape, causal masking, deterministic initialization without changing the caller's RNG state, invalid-input handling, BF16 inference, gradient flow through a 256-block reduced-width stress model (without an optimizer step), and activation stability across all 256 blocks for three initialization seeds. A full-width 256 × 512 CPU forward pass was also run with a reduced 128-token vocabulary; it returned finite logits. The default vocabulary's exact parameter count and memory estimate are computed separately.

## Boundaries

- Stable initialization is not training.
- A nonzero gradient check is a numerical test, not a model update.
- No programming capability is claimed without learned weights and held-out task evaluations.
- "Perfect weights" cannot be derived from layer count or hand-picked constants alone.
