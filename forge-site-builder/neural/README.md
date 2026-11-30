# FORGE Neural Core

Trainable decoder-only Transformer specialized for software-engineering text. The Python engine is separate from Vercel's static UI and is not executed inside a Vercel Serverless Function.

Architecture: 256 decoder blocks, hidden width 512, 8 causal attention heads, 1,024-unit GELU feed-forward layers, RoPE, LayerNorm, DeepNorm initialization, 16,384-token BPE vocabulary, tied input/output embeddings, and 4,096-token context.

Input is a tokenizer ID mapped through an embedding table with 16,384 rows and 512 columns. The output has 16,384 logits per position, one score per next-token candidate. This is the standard next-token language-model interface.

The selected architecture has about 546 million trainable parameters. FP32 weights alone require about 2.0 GiB; mixed-precision weights about 1.0 GiB. Gradients, optimizer states, and activations need several more GiB. This is not a small mobile model; practical training needs a CUDA GPU with substantial VRAM.

DeepNorm initialization uses alpha=(2M)^(1/4) and beta=(8M)^(-1/4) for a decoder with M blocks. This stabilizes initialization but does not teach programming. No trained weights or checkpoint are included. Training requires a large licensed corpus, deduplication, secret and personal-data removal, held-out tests, and human review. Perfect weights cannot be guaranteed.

Prepare data:
    python -m pip install -r requirements.txt
    python prepare_data.py --input ./corpus.jsonl --output ./data

Train on CUDA:
    python train.py --config config.json --data ./data --output ./checkpoints --steps 10000 --batch-size 1 --sequence-length 1024 --gradient-accumulation 16

Generate:
    python generate.py --checkpoint ./checkpoints/step-10000.pt --tokenizer ./data/tokenizer.json --prompt "Create a tested Python CLI"

JSONL rows may contain text, prompt plus completion, or messages. A project folder can also be used as a private reference corpus, but one project alone cannot teach general programming. Use only data you own or are licensed to use. Start by testing the model with a tiny ForgeConfig before attempting full training.