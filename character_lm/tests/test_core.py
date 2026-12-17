import torch

from charlm.config import ModelConfig
from charlm.model import CharacterTransformer
from charlm.unicode_codec import BOS_ID, EOS_ID, decode, encode


def test_unicode_character_roundtrip():
    text = "Olá, 世界! العربية — ไทย 😀"
    encoded = encode(text)
    assert len(encoded) == len(text)
    assert decode(encoded) == text


def test_nfc_normalization():
    encoded = encode("a\u0301")
    assert decode(encoded) == "á"
    assert len(encoded) == 1


def test_special_tokens_are_not_decoded_as_text():
    ids = encode("abc", add_bos=True, add_eos=True)
    assert ids[0] == BOS_ID
    assert ids[-1] == EOS_ID
    assert decode(ids) == "abc"


def test_model_forward_and_backward():
    config = ModelConfig(
        d_model=64,
        n_layers=2,
        n_heads=4,
        ffn_multiplier=2,
        max_seq_len=32,
        dropout=0.0,
        gradient_checkpointing=False,
    )
    model = CharacterTransformer(config)
    inputs = torch.tensor([[BOS_ID, ord("a"), ord("b"), ord("c")]], dtype=torch.long)
    targets = torch.tensor([[ord("a"), ord("b"), ord("c"), EOS_ID]], dtype=torch.long)
    result = model(inputs, targets)
    assert result["loss"].ndim == 0
    assert torch.isfinite(result["loss"])
    result["loss"].backward()
    assert model.high_head.weight.grad is not None


def test_generation_returns_unicode_codepoints():
    config = ModelConfig(
        d_model=64,
        n_layers=2,
        n_heads=4,
        ffn_multiplier=2,
        max_seq_len=32,
        dropout=0.0,
        gradient_checkpointing=False,
    )
    model = CharacterTransformer(config)
    prompt = torch.tensor([[BOS_ID, ord("x")]], dtype=torch.long)
    result = model.generate(prompt, max_new_tokens=4, temperature=0.0, top_k=0)
    assert result.shape[0] == 1
    assert result.shape[1] >= 2
    for value in result[0, 2:].tolist():
        if value == EOS_ID:
            break
        assert 0 <= value <= 0x10FFFF
        assert not 0xD800 <= value <= 0xDFFF
