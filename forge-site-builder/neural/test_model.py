import torch
from model import ForgeCodeModel, ForgeConfig


def main():
    config = ForgeConfig(vocab_size=128, hidden_size=64, layers=2, attention_heads=4, intermediate_size=128, max_sequence_length=32, gradient_checkpointing=True)
    model = ForgeCodeModel(config)
    model.train()
    tokens = torch.randint(0, config.vocab_size, (2, 16))
    result = model(tokens, tokens)
    assert result["logits"].shape == (2, 16, config.vocab_size)
    assert result["loss"] is not None and torch.isfinite(result["loss"])
    result["loss"].backward()
    assert model.blocks[0].attention.q_proj.weight.grad is not None
    model.eval()
    with torch.no_grad():
        assert model(tokens)["logits"].shape == (2, 16, config.vocab_size)
    print({"status": "passed", "parameter_count": model.parameter_count(), "loss": float(result["loss"].detach())})


if __name__ == "__main__":
    main()
