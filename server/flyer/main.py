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
