import torch
from omnia_ai import BrainConfig, OmniaBrain
from omnia_ai.tokenizer import ByteTokenizer

def test_forward_shapes():
    config = BrainConfig.compact()
    model = OmniaBrain(config)
    ids = torch.randint(4, config.vocab_size, (2, 12))
    out = model(ids)
    assert out["logits"].shape == (2, 12, config.vocab_size)
    assert out["classification"].shape == (2, config.num_classes)
    assert out["numeric"].shape == (2,)
    assert out["actions"].shape == (2, config.action_size)
    assert out["embedding"].shape == (2, config.hidden_size)

def test_multimodal_inputs():
    config = BrainConfig.compact()
    model = OmniaBrain(config)
    ids = torch.randint(4, config.vocab_size, (2, 8))
    modalities = {
        "numeric": torch.randn(2, 3, config.modality_dims["numeric"]),
        "image": torch.randn(2, 2, config.modality_dims["image"])
    }
    output = model(ids, modality_inputs=modalities)
    assert output["logits"].shape == (2, 8, config.vocab_size)
    assert output["hidden_states"].shape[1] == 13

def test_tokenizer_roundtrip():
    tokenizer = ByteTokenizer()
    value = "OMNIA cérebro"
    assert tokenizer.decode(tokenizer.encode(value)) == value

def test_checkpoint_roundtrip(tmp_path):
    model = OmniaBrain(BrainConfig.compact())
    path = tmp_path / "omnia.pt"
    model.save_checkpoint(path)
    restored = OmniaBrain.load_checkpoint(path)
    assert restored.config.hidden_size == model.config.hidden_size
