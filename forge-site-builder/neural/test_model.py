import math

import torch

from model import ForgeCodeModel, ForgeConfig


def make_config(**overrides):
    values = {
        "vocab_size": 128,
        "hidden_size": 64,
        "layers": 2,
        "attention_heads": 4,
        "key_value_heads": 2,
        "intermediate_size": 128,
        "max_sequence_length": 32,
        "dropout": 0.0,
        "init_seed": 2026,
        "gradient_checkpointing": True,
    }
    values.update(overrides)
    return ForgeConfig(**values)


def test_output_and_loss():
    config = make_config()
    model = ForgeCodeModel(config)
    tokens = torch.randint(0, config.vocab_size, (2, 16), dtype=torch.long)
    result = model(tokens, tokens)
    assert result["logits"].shape == (2, 16, config.vocab_size)
    assert result["loss"] is not None
    assert torch.isfinite(result["loss"])
    assert torch.isfinite(result["logits"]).all()


def test_causal_mask():
    config = make_config()
    model = ForgeCodeModel(config).eval()
    first = torch.tensor([[3, 4, 5, 6]], dtype=torch.long)
    second = torch.tensor([[3, 4, 5, 91]], dtype=torch.long)
    with torch.no_grad():
        output_first = model(first)["logits"]
        output_second = model(second)["logits"]
    assert torch.allclose(
        output_first[:, :3],
        output_second[:, :3],
        atol=1e-5,
        rtol=1e-5,
    )


def test_reproducible_initialization():
    config = make_config(init_seed=73)
    first = ForgeCodeModel(config)
    second = ForgeCodeModel(config)
    assert torch.equal(first.token_embeddings.weight, second.token_embeddings.weight)
    assert torch.equal(
        first.blocks[0].attention.query.weight,
        second.blocks[0].attention.query.weight,
    )
    assert first.parameter_count() == second.parameter_count()


def test_global_rng_is_preserved():
    torch.manual_seed(891)
    before = torch.random.get_rng_state()
    ForgeCodeModel(make_config())
    after = torch.random.get_rng_state()
    assert torch.equal(before, after)


def test_invalid_inputs():
    model = ForgeCodeModel(make_config(max_sequence_length=8))
    try:
        model(torch.ones((1, 9), dtype=torch.long))
    except ValueError:
        pass
    else:
        raise AssertionError("Oversized input was accepted")

    try:
        model(torch.ones((1, 4), dtype=torch.float32))
    except TypeError:
        pass
    else:
        raise AssertionError("Floating-point token IDs were accepted")

    try:
        model(torch.tensor([[4]], dtype=torch.long), torch.tensor([[4]], dtype=torch.long))
    except ValueError:
        pass
    else:
        raise AssertionError("A one-token labeled sequence was accepted")


def test_bfloat16_inference():
    model = ForgeCodeModel(make_config()).eval().to(torch.bfloat16)
    tokens = torch.randint(0, 128, (1, 16), dtype=torch.long)
    with torch.no_grad():
        logits = model(tokens)["logits"]
    assert logits.dtype == torch.bfloat16
    assert torch.isfinite(logits).all()


def test_256_layer_gradient_flow():
    config = make_config(
        vocab_size=96,
        hidden_size=32,
        layers=256,
        attention_heads=4,
        key_value_heads=2,
        intermediate_size=64,
        max_sequence_length=16,
    )
    model = ForgeCodeModel(config).train()
    tokens = torch.randint(0, config.vocab_size, (1, 8), dtype=torch.long)
    loss = model(tokens, tokens)["loss"]
    assert loss is not None and torch.isfinite(loss)
    loss.backward()

    first_gradient = model.blocks[0].attention.query.weight.grad
    last_gradient = model.blocks[-1].attention.query.weight.grad
    assert first_gradient is not None and torch.isfinite(first_gradient).all()
    assert last_gradient is not None and torch.isfinite(last_gradient).all()
    assert first_gradient.norm().item() > 0
    assert last_gradient.norm().item() > 0

    return {
        "first_query_gradient_norm": first_gradient.norm().item(),
        "last_query_gradient_norm": last_gradient.norm().item(),
        "output_loss": loss.item(),
    }


def test_256_layer_activation_stability():
    reports = []
    for seed in (2026, 2027, 2028):
        config = make_config(
            vocab_size=96,
            hidden_size=128,
            layers=256,
            attention_heads=8,
            key_value_heads=4,
            intermediate_size=256,
            max_sequence_length=16,
            init_seed=seed,
        )
        model = ForgeCodeModel(config).eval()
        layer_rms = []
        hooks = [
            block.register_forward_hook(
                lambda module, inputs, output: layer_rms.append(
                    float(output.detach().float().square().mean().sqrt())
                )
            )
            for block in model.blocks
        ]
        tokens = torch.randint(0, config.vocab_size, (1, 16), dtype=torch.long)
        with torch.no_grad():
            logits = model(tokens)["logits"]
        for hook in hooks:
            hook.remove()

        assert len(layer_rms) == 256
        assert torch.isfinite(logits).all()
        assert min(layer_rms) > 0.005
        assert max(layer_rms) < 0.1

        reports.append({
            "seed": seed,
            "layers_measured": len(layer_rms),
            "minimum_hidden_rms": min(layer_rms),
            "maximum_hidden_rms": max(layer_rms),
        })
        del model

    return reports


def test_full_architecture_parameter_estimate():
    config = ForgeConfig()
    estimated = ForgeConfig.estimated_parameter_count(config)
    expected = 478_708_736
    assert estimated == expected
    residual_std = config.init_std / math.sqrt(2 * config.layers)
    assert math.isclose(residual_std, 0.000883883476, rel_tol=1e-6)
    return {
        "parameters": estimated,
        "fp32_gib": estimated * 4 / (1024 ** 3),
        "fp16_gib": estimated * 2 / (1024 ** 3),
        "residual_std": residual_std,
    }


def run():
    torch.set_num_threads(2)
    checks = [
        test_output_and_loss,
        test_causal_mask,
        test_reproducible_initialization,
        test_global_rng_is_preserved,
        test_invalid_inputs,
        test_bfloat16_inference,
    ]
    results = []
    for check in checks:
        check()
        results.append({"test": check.__name__, "passed": True})

    results.append({
        "test": "test_256_layer_gradient_flow",
        "passed": True,
        **test_256_layer_gradient_flow(),
    })
    results.append({
        "test": "test_256_layer_activation_stability",
        "passed": True,
        "seeds": test_256_layer_activation_stability(),
    })
    results.append({
        "test": "test_full_architecture_parameter_estimate",
        "passed": True,
        **test_full_architecture_parameter_estimate(),
    })

    print({"status": "passed", "tests": results})


if __name__ == "__main__":
    run()
