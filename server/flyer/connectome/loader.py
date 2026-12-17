from __future__ import annotations

import csv
from dataclasses import dataclass
from pathlib import Path
from typing import Any

import torch


VALID_SEXES = {"male", "female"}


@dataclass(frozen=True)
class NeuronRecord:
    sex: str
    neuron_id: str
    cell_type: str
    coordinates: tuple[float, float, float] | None


@dataclass
class ConnectomeGraph:
    neurons: list[NeuronRecord]
    edge_index: torch.Tensor
    edge_weight: torch.Tensor
    edge_confidence: torch.Tensor
    metadata: dict[str, Any]


def _read_rows(path: Path) -> list[dict[str, str]]:
    with path.open("r", encoding="utf-8-sig", newline="") as handle:
        return list(csv.DictReader(handle))


def _sex(value: str) -> str:
    normalized = value.strip().lower()
    if normalized not in VALID_SEXES:
        raise ValueError(f"sex must be one of {sorted(VALID_SEXES)}, got {value!r}")
    return normalized


def load_normalized_connectome(neurons_path: str | Path, edges_path: str | Path) -> ConnectomeGraph:
    """Load normalized CSVs while keeping male/female source graphs disjoint.

    Neuron CSV columns: sex, neuron_id, optional cell_type, optional x/y/z.
    Edge CSV columns: sex, source_neuron, target_neuron, weight, optional confidence.
    A sex-qualified key prevents homologous neurons from being collapsed.
    """
    node_rows = _read_rows(Path(neurons_path))
    edge_rows = _read_rows(Path(edges_path))
    neurons: list[NeuronRecord] = []
    node_index: dict[tuple[str, str], int] = {}

    for row in node_rows:
        sex = _sex(row.get("sex", ""))
        neuron_id = row.get("neuron_id", "").strip()
        if not neuron_id:
            raise ValueError("neuron_id cannot be empty")
        key = (sex, neuron_id)
        if key in node_index:
            raise ValueError(f"duplicate neuron key: {key}")
        coordinates = None
        if all(row.get(axis, "").strip() for axis in ("x", "y", "z")):
            coordinates = tuple(float(row[axis]) for axis in ("x", "y", "z"))
        node_index[key] = len(neurons)
        neurons.append(
            NeuronRecord(
                sex=sex,
                neuron_id=neuron_id,
                cell_type=row.get("cell_type", "").strip(),
                coordinates=coordinates,
            )
        )

    sources: list[int] = []
    targets: list[int] = []
    weights: list[float] = []
    confidences: list[float] = []

    for row in edge_rows:
        sex = _sex(row.get("sex", ""))
        source_id = row.get("source_neuron", "").strip()
        target_id = row.get("target_neuron", "").strip()
        source_key = (sex, source_id)
        target_key = (sex, target_id)
        if source_key not in node_index or target_key not in node_index:
            raise ValueError(f"edge references an unknown {sex} neuron: {source_id} -> {target_id}")
        weight = float(row.get("weight", "1"))
        confidence = float(row.get("confidence", "1"))
        if weight < 0:
            raise ValueError("synapse weight cannot be negative")
        if not 0 <= confidence <= 1:
            raise ValueError("confidence must be within [0, 1]")
        sources.append(node_index[source_key])
        targets.append(node_index[target_key])
        weights.append(weight)
        confidences.append(confidence)

    edge_index = torch.tensor([sources, targets], dtype=torch.long)
    if not sources:
        edge_index = torch.empty((2, 0), dtype=torch.long)

    return ConnectomeGraph(
        neurons=neurons,
        edge_index=edge_index,
        edge_weight=torch.tensor(weights, dtype=torch.float32),
        edge_confidence=torch.tensor(confidences, dtype=torch.float32),
        metadata={
            "neuron_count": len(neurons),
            "edge_count": len(sources),
            "male_neurons": sum(neuron.sex == "male" for neuron in neurons),
            "female_neurons": sum(neuron.sex == "female" for neuron in neurons),
            "cross_sex_edges_created": 0,
            "source_format": "normalized_csv",
        },
    )
