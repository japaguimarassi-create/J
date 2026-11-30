import argparse
from pathlib import Path

import torch
from tokenizers import Tokenizer

from model import ForgeCodeModel, ForgeConfig


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--checkpoint", type=Path, required=True)
    parser.add_argument("--tokenizer", type=Path, required=True)
    parser.add_argument("--prompt", required=True)
    parser.add_argument("--max-new-tokens", type=int, default=512)
    parser.add_argument("--temperature", type=float, default=0.7)
    parser.add_argument("--top-k", type=int, default=40)
    args = parser.parse_args()

    saved = torch.load(args.checkpoint, map_location="cpu", weights_only=False)
    config = ForgeConfig(**saved["config"])
    model = ForgeCodeModel(config)
    model.load_state_dict(saved["model"])
    model.eval()
    tokenizer = Tokenizer.from_file(str(args.tokenizer))
    device = torch.device("cuda" if torch.cuda.is_available() else "cpu")
    model.to(device)
    ids = tokenizer.encode(args.prompt).ids
    if not ids:
        ids = [tokenizer.token_to_id("<bos>")]
    input_ids = torch.tensor([ids], dtype=torch.long, device=device)

    for _ in range(args.max_new_tokens):
        context = input_ids[:, -config.max_sequence_length :]
        with torch.no_grad():
            logits = model(context)["logits"][:, -1, :].float()[0]
        logits = logits / max(args.temperature, 1e-5)
        if args.top_k > 0:
            values, _ = torch.topk(logits, min(args.top_k, logits.numel()))
            logits[logits < values[-1]] = -torch.inf
        probabilities = torch.softmax(logits, dim=-1)
        next_token = torch.multinomial(probabilities, num_samples=1).view(1, 1)
        input_ids = torch.cat((input_ids, next_token), dim=1)
        if next_token.item() == tokenizer.token_to_id("<eos>"):
            break

    print(tokenizer.decode(input_ids[0].tolist(), skip_special_tokens=True))


if __name__ == "__main__":
    main()
