import pytest

torch = pytest.importorskip("torch")

from flyer.core.network import FlyerConfig, FlyerNetwork


def test_network_combines_sparse_graph_context_with_language_and_action_heads():
    config = FlyerConfig(
        vocab_size=259,
        hidden_size=32,
        layers=1,
        heads=4,
        max_sequence_length=16,
        graph_message_layers=1,
        graph_feature_size=3,
        dropout=0.0,
    )
    model = FlyerNetwork(config, action_count=9)
    node_features = torch.randn(3, 3)
    edge_index = torch.tensor([[0, 1, 2], [1, 2, 0]], dtype=torch.long)
    graph_context = model.encode_connectome(node_features, edge_index)
    input_ids = torch.tensor([[256, 72, 73, 257]], dtype=torch.long)
    output = model(input_ids, graph_context=graph_context)
    assert output["logits"].shape == (1, 4, 259)
    assert output["action_logits"].shape == (1, 9)
    assert output["state_values"].shape == (1,)


def test_sparse_layer_rejects_invalid_edge_indices():
    config = FlyerConfig(hidden_size=32, heads=4, graph_feature_size=3)
    model = FlyerNetwork(config)
    nodes = torch.randn(2, 32)
    invalid_edges = torch.tensor([[0, 2], [1, 0]], dtype=torch.long)
    with pytest.raises(ValueError):
        model.connectome_layers[0](nodes, invalid_edges)
