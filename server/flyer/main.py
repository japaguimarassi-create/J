from __future__ import annotations

import os
from typing import Any

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field

from flyer.agents.games import create_game_plan
from flyer.training.pipeline import training_overview

app = FastAPI(title="Flyer-AI API", version="0.1.0")

origins = [item.strip() for item in os.getenv("FLYER_CORS_ORIGINS", "http://localhost:5173").split(",") if item.strip()]
app.add_middleware(
    CORSMiddleware,
    allow_origins=origins,
    allow_credentials=False,
    allow_methods=["GET", "POST"],
    allow_headers=["Content-Type"],
)


class ChatRequest(BaseModel):
    message: str = Field(min_length=1, max_length=12000)


class GameRequest(BaseModel):
    message: str = Field(min_length=1, max_length=3000)


@app.get("/api/v1/health")
def health() -> dict[str, Any]:
    return {
        "service": "flyer-ai",
        "status": "online",
        "inference_ready": False,
        "model_weights_loaded": False,
        "teacher_integration": "locked_pending_morse256_validation",
    }


@app.post("/api/v1/chat")
def chat(request: ChatRequest) -> dict[str, Any]:
    return {
        "ready": False,
        "state": "model_not_trained",
        "message": (
            "A interface e a API da Flyer-AI estão ativas, mas o modelo ainda não foi treinado. "
            "Não vou simular uma resposta de IA: primeiro precisamos validar os dados, treinar o núcleo "
            "e aprovar as avaliações."
        ),
    }


@app.post("/api/v1/games/plan")
def game_plan(request: GameRequest) -> dict[str, Any]:
    return create_game_plan(request.message)


@app.get("/api/v1/training")
def training_status() -> dict[str, Any]:
    return training_overview()


@app.get("/api/v1/version")
def version() -> dict[str, str]:
    return {"name": "Flyer-AI", "version": "0.1.0", "branch": "Flyer-AI"}


@app.get("/api/v1/connectome/graph")
def connectome_graph(node_limit: int = 30000, edge_limit: int = 60000) -> dict[str, Any]:
    from pathlib import Path

    neurons_path = os.getenv("FLYER_CONNECTOME_NEURONS")
    edges_path = os.getenv("FLYER_CONNECTOME_EDGES")
    if not neurons_path or not edges_path:
        return {"ready": False, "state": "dataset_not_configured", "message": "Conectoma real ainda não foi conectado ao servidor.", "graph": None}
    if not 1 <= node_limit <= 100000 or not 1 <= edge_limit <= 180000:
        return {"ready": False, "state": "invalid_limits", "message": "Limites de visualização inválidos.", "graph": None}
    try:
        from flyer.connectome.loader import load_normalized_connectome
        graph = load_normalized_connectome(Path(neurons_path), Path(edges_path))
        selected_nodes = []
        old_to_new: dict[int, str] = {}
        for old_index, neuron in enumerate(graph.neurons):
            if len(selected_nodes) >= node_limit:
                break
            if neuron.coordinates is None:
                continue
            key = f"{neuron.sex}:{neuron.neuron_id}"
            old_to_new[old_index] = key
            x, y, z = neuron.coordinates
            selected_nodes.append({"id": key, "sex": neuron.sex, "x": x, "y": y, "z": z})
        source_indices = graph.edge_index[0].tolist()
        target_indices = graph.edge_index[1].tolist()
        weights = graph.edge_weight.tolist()
        selected_edges = []
        for source, target, weight in zip(source_indices, target_indices, weights):
            source_key = old_to_new.get(source)
            target_key = old_to_new.get(target)
            if source_key is None or target_key is None:
                continue
            selected_edges.append({"source": source_key, "target": target_key, "weight": weight})
            if len(selected_edges) >= edge_limit:
                break
        if not selected_nodes:
            return {"ready": False, "state": "coordinates_missing", "message": "Conectoma encontrado, mas sem coordenadas 3D utilizáveis.", "graph": None}
        return {
            "ready": True,
            "state": "structural_graph_loaded",
            "message": "Grafo anatômico carregado. Atividade neural dinâmica ainda não foi simulada.",
            "graph": {
                "nodes": selected_nodes,
                "edges": selected_edges,
                "metadata": {
                    **graph.metadata,
                    "displayed_nodes": len(selected_nodes),
                    "displayed_edges": len(selected_edges),
                    "activity_data_available": False
                }
            }
        }
    except (OSError, ValueError, KeyError) as error:
        return {"ready": False, "state": "connectome_load_error", "message": f"Falha ao carregar conectoma normalizado: {error}", "graph": None}
