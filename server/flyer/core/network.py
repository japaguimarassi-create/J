from __future__ import annotations

from dataclasses import dataclass
from typing import Optional

import torch
from torch import Tensor, nn


@dataclass
class FlyerConfig:
    vocab_size: int = 259
    hidden_size: int = 256
    layers: int = 4
    heads: int = 8
    max_sequence_length: int = 1024
    graph_message_layers: int = 2
    graph_feature_size: int = 16
    dropout: float = 0.1


class SparseConnectomeLayer(nn.Module):
    """Sparse edge message passing; no dense adjacency matrix is created."""

    def __init__(self, hidden_size: int, edge_chunk_size: int = 131072) -> None:
        super().__init__()
        self.message = nn.Linear(hidden_size, hidden_size, bias=False)
        self.gate = nn.Linear(hidden_size * 2, hidden_size)
        self.update = nn.Sequential(
            nn.Linear(hidden_size * 2, hidden_size),
            nn.GELU(),
            nn.Linear(hidden_size, hidden_size),
        )
        self.norm = nn.LayerNorm(hidden_size)
        self.edge_chunk_size = edge_chunk_size

    def forward(self, nodes: Tensor, edge_index: Tensor, edge_weight: Optional[Tensor] = None) -> Tensor:
        if edge_index.ndim != 2 or edge_index.shape[0] != 2:
            raise ValueError("edge_index must have shape [2, edge_count]")
        if edge_index.dtype != torch.long:
            raise TypeError("edge_index must use torch.int64 indices")
        count = nodes.shape[0]
        if edge_index.numel() and (edge_index.min() < 0 or edge_index.max() >= count):
            raise ValueError("edge_index references a node outside the graph")

        edge_count = edge_index.shape[1]
        aggregate = torch.zeros_like(nodes)
        degree = nodes.new_zeros((count, 1))
        if edge_weight is None:
            edge_weight = nodes.new_ones((edge_count,))
        if edge_weight.numel() != edge_count:
            raise ValueError("edge_weight length must match edge count")

        for start in range(0, edge_count, self.edge_chunk_size):
            stop = min(start + self.edge_chunk_size, edge_count)
            source = edge_index[0, start:stop]
            target = edge_index[1, start:stop]
            weights = edge_weight[start:stop].to(dtype=nodes.dtype).unsqueeze(-1)
            messages = self.message(nodes.index_select(0, source)) * weights
            aggregate.index_add_(0, target, messages)
            degree.index_add_(0, target, weights.abs())

        aggregate = aggregate / degree.clamp_min(1.0)
        joined = torch.cat((nodes, aggregate), dim=-1)
        gate = torch.sigmoid(self.gate(joined))
        return self.norm(nodes + gate * self.update(joined))


class FlyerNetwork(nn.Module):
    """Language/action transformer conditioned by a sparse connectome encoder.

    The graph is supplied as validated node features and edge records. This
    class does not fabricate biological neurons, synapses, or physiology.
    """

    def __init__(self, config: FlyerConfig = FlyerConfig(), action_count: int = 512) -> None:
        super().__init__()
        if config.hidden_size % config.heads:
            raise ValueError("hidden_size must be divisible by heads")
        self.config = config
        self.token_embedding = nn.Embedding(config.vocab_size, config.hidden_size)
        self.position_embedding = nn.Embedding(config.max_sequence_length, config.hidden_size)
        encoder_layer = nn.TransformerEncoderLayer(
            d_model=config.hidden_size,
            nhead=config.heads,
            dim_feedforward=config.hidden_size * 4,
            dropout=config.dropout,
            batch_first=True,
            norm_first=True,
            activation="gelu",
        )
        self.sequence_encoder = nn.TransformerEncoder(encoder_layer, num_layers=config.layers)
        self.connectome_input = nn.Linear(config.graph_feature_size, config.hidden_size)
        self.connectome_layers = nn.ModuleList(
            SparseConnectomeLayer(config.hidden_size) for _ in range(config.graph_message_layers)
        )
        self.graph_projection = nn.Sequential(nn.Linear(config.hidden_size, config.hidden_size), nn.Tanh())
        self.final_norm = nn.LayerNorm(config.hidden_size)
        self.language_head = nn.Linear(config.hidden_size, config.vocab_size, bias=False)
        self.action_head = nn.Linear(config.hidden_size, action_count)
        self.value_head = nn.Linear(config.hidden_size, 1)

    def encode_connectome(
        self,
        node_features: Tensor,
        edge_index: Tensor,
        edge_weight: Optional[Tensor] = None,
    ) -> Tensor:
        if node_features.ndim != 2 or node_features.shape[1] != self.config.graph_feature_size:
            raise ValueError("node_features must match graph_feature_size")
        if node_features.shape[0] == 0:
            raise ValueError("connectome must contain at least one neuron")
        hidden = self.connectome_input(node_features)
        for layer in self.connectome_layers:
            hidden = layer(hidden, edge_index, edge_weight)
        return hidden.mean(dim=0)

    def forward(
        self,
        input_ids: Tensor,
        graph_context: Optional[Tensor] = None,
        attention_mask: Optional[Tensor] = None,
    ) -> dict[str, Tensor]:
        if input_ids.ndim != 2:
            raise ValueError("input_ids must have shape [batch, sequence]")
        _, sequence_length = input_ids.shape
        if sequence_length > self.config.max_sequence_length:
            raise ValueError("sequence exceeds max_sequence_length")

        positions = torch.arange(sequence_length, device=input_ids.device).unsqueeze(0)
        hidden = self.token_embedding(input_ids) + self.position_embedding(positions)
        if graph_context is not None:
            if graph_context.ndim == 1:
                graph_context = graph_context.unsqueeze(0)
            if graph_context.shape[-1] != self.config.hidden_size:
                raise ValueError("graph_context hidden dimension does not match model")
            hidden = hidden + self.graph_projection(graph_context).unsqueeze(1)

        padding_mask = None if attention_mask is None else ~attention_mask.bool()
        causal_mask = torch.triu(
            torch.ones(sequence_length, sequence_length, device=input_ids.device, dtype=torch.bool),
            diagonal=1,
        )
        hidden = self.sequence_encoder(hidden, mask=causal_mask, src_key_padding_mask=padding_mask)
        hidden = self.final_norm(hidden)
        pooled = hidden[:, -1]
        return {
            "logits": self.language_head(hidden),
            "action_logits": self.action_head(pooled),
            "state_values": self.value_head(pooled).squeeze(-1),
            "hidden_states": hidden,
        }
