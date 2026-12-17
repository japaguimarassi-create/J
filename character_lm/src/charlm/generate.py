import argparse

import torch

from .config import ModelConfig
from .model import CharacterTransformer
from .unicode_codec import decode, encode


def main():
    parser = argparse.ArgumentParser(description="Generate text with a trained character-level model.")
    parser.add_argument("--checkpoint", default="checkpoints/last.pt")
    parser.add_argument("--prompt", default="Olá")
    parser.add_argument("--max-new-tokens", type=int, default=300)
    parser.add_argument("--temperature", type=float, default=0.8)
    parser.add_argument("--top-k", type=int, default=40)
    args = parser.parse_args()

    device = torch.device("cuda" if torch.cuda.is_available() else "cpu")
    payload = torch.load(args.checkpoint, map_location=device, weights_only=False)
    config = ModelConfig(**payload["config"])
    model = CharacterTransformer(config).to(device)
    model.load_state_dict(payload["model"])
    model.eval()

    input_ids = torch.tensor(
        [encode(args.prompt, add_bos=True)],
        dtype=torch.long,
        device=device,
    )
    output = model.generate(
        input_ids,
        max_new_tokens=args.max_new_tokens,
        temperature=args.temperature,
        top_k=args.top_k,
    )
    print(decode(output[0].tolist()))


if __name__ == "__main__":
    main()
