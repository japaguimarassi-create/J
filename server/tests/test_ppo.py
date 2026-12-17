import pytest

torch = pytest.importorskip("torch")

from flyer.core.network import FlyerConfig, FlyerNetwork
from flyer.training.ppo import PPOConfig, clipped_ppo_loss, ppo_update_step


def test_ppo_update_changes_model_parameters():
    config = FlyerConfig(vocab_size=259, hidden_size=32, layers=1, heads=4, max_sequence_length=8, graph_message_layers=0, graph_feature_size=3, dropout=0.0)
    model = FlyerNetwork(config, action_count=5)
    optimizer = torch.optim.AdamW(model.parameters(), lr=1e-3)
    batch = {
        "input_ids": torch.tensor([[256, 10, 11, 257], [256, 12, 13, 257]]),
        "actions": torch.tensor([1, 3]),
        "old_log_probabilities": torch.tensor([-1.4, -1.5]),
        "advantages": torch.tensor([0.7, -0.2]),
        "returns": torch.tensor([0.8, -0.1])
    }
    before = model.action_head.weight.detach().clone()
    result = ppo_update_step(model, batch, optimizer)
    assert result["loss"] == result["loss"]
    assert not torch.equal(before, model.action_head.weight.detach())


def test_ppo_loss_rejects_wrong_batch_shapes():
    logits = torch.randn(2, 4)
    with pytest.raises(ValueError):
        clipped_ppo_loss(
            logits,
            torch.tensor([1]),
            torch.tensor([-1.0, -1.0]),
            torch.tensor([0.5, 0.2]),
            torch.tensor([0.0, 0.0]),
            torch.tensor([0.2, 0.3])
        )
