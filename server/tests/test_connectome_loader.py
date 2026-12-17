import csv

import pytest

torch = pytest.importorskip("torch")

from flyer.connectome.loader import load_normalized_connectome


def write_csv(path, fieldnames, rows):
    with path.open("w", newline="", encoding="utf-8") as handle:
        writer = csv.DictWriter(handle, fieldnames=fieldnames)
        writer.writeheader()
        writer.writerows(rows)


def test_male_and_female_neurons_remain_distinct(tmp_path):
    nodes = tmp_path / "neurons.csv"
    edges = tmp_path / "edges.csv"
    write_csv(nodes, ["sex", "neuron_id", "cell_type"], [
        {"sex": "male", "neuron_id": "A", "cell_type": "sensory"},
        {"sex": "male", "neuron_id": "B", "cell_type": "motor"},
        {"sex": "female", "neuron_id": "A", "cell_type": "sensory"},
        {"sex": "female", "neuron_id": "B", "cell_type": "motor"}
    ])
    write_csv(edges, ["sex", "source_neuron", "target_neuron", "weight"], [
        {"sex": "male", "source_neuron": "A", "target_neuron": "B", "weight": "3"},
        {"sex": "female", "source_neuron": "A", "target_neuron": "B", "weight": "5"}
    ])
    graph = load_normalized_connectome(nodes, edges)
    assert graph.metadata["neuron_count"] == 4
    assert graph.metadata["male_neurons"] == 2
    assert graph.metadata["female_neurons"] == 2
    assert graph.metadata["cross_sex_edges_created"] == 0
    assert graph.edge_index.tolist() == [[0, 2], [1, 3]]


def test_orphan_edges_are_rejected(tmp_path):
    nodes = tmp_path / "neurons.csv"
    edges = tmp_path / "edges.csv"
    write_csv(nodes, ["sex", "neuron_id"], [{"sex": "male", "neuron_id": "A"}])
    write_csv(edges, ["sex", "source_neuron", "target_neuron"], [
        {"sex": "female", "source_neuron": "A", "target_neuron": "A"}
    ])
    with pytest.raises(ValueError):
        load_normalized_connectome(nodes, edges)
