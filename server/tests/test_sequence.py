import pytest

torch = pytest.importorskip("torch")

from flyer.core.network import FlyerConfig, FlyerNetwork
from flyer.training.sequence import train_causal_sequence_step


def test_sequence_step_updates_model():
    config = FlyerConfig(vocab_size=259, hidden_size=32, layers=1, heads=4, max_sequence_length=8, graph_message_layers=0, graph_feature_size=3, dropout=0.0)
    model = FlyerNetwork(config)
    optimizer = torch.optim.AdamW(model.parameters(), lr=1e-3)
    batch = {"input_ids": torch.tensor([[256, 10, 11, 257, 258]])}
    before = model.language_head.weight.detach().clone()
    metrics = train_causal_sequence_step(model, batch, optimizer)
    assert metrics["tokens"] == 3
    assert metrics["loss"] == metrics["loss"]
    assert not torch.equal(before, model.language_head.weight.detach())


def test_sequence_step_rejects_only_padding_targets():
    config = FlyerConfig(vocab_size=259, hidden_size=32, layers=1, heads=4, max_sequence_length=8, graph_message_layers=0, graph_feature_size=3, dropout=0.0)
    model = FlyerNetwork(config)
    optimizer = torch.optim.AdamW(model.parameters(), lr=1e-3)
    with pytest.raises(ValueError):
        train_causal_sequence_step(model, {"input_ids": torch.tensor([[256, 258, 258]])}, optimizer)
