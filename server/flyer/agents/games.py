from __future__ import annotations

import re
from typing import Any


_GAME_PATTERNS = (
    r"quero que você jogue",
    r"quero que voce jogue",
    r"quero jogar",
    r"jogue",
    r"play",
    r"play the game",
)


def parse_game_request(message: str) -> dict[str, str | None]:
    text = message.strip()
    platform = None
    game_text = text

    match = re.search(r"\s+(?:em|no|na|nos|nas|on|in)\s+(.+)$", text, flags=re.IGNORECASE)
    if match:
        platform = match.group(1).strip()
        game_text = text[: match.start()].strip()

    for pattern in _GAME_PATTERNS:
        cleaned = re.sub(pattern, "", game_text, count=1, flags=re.IGNORECASE).strip()
        if cleaned != game_text:
            game_text = cleaned
            break

    game_text = re.sub(r"^[\s:,-]+|[\s?.!,]+$", "", game_text).strip()
    return {"game": game_text or None, "platform": platform or None, "source_text": text}


def create_game_plan(message: str) -> dict[str, Any]:
    parsed = parse_game_request(message)
    if not parsed["game"]:
        return {
            "ready": False,
            "state": "needs_game_name",
            "message": "Informe o nome do jogo. Para uma plataforma, use: quero jogar NOME DO JOGO em NOME DA PLATAFORMA.",
            "parsed": parsed,
        }

    first_step = (
        f"Localizar o jogo '{parsed['game']}' na plataforma '{parsed['platform']}'."
        if parsed["platform"]
        else f"Identificar uma fonte ou ambiente autorizado para '{parsed['game']}'."
    )
    return {
        "ready": False,
        "state": "plan_created_adapter_missing",
        "message": (
            f"Pedido identificado: {parsed['game']}. "
            + (f"Plataforma indicada: {parsed['platform']}. " if parsed["platform"] else "")
            + "O plano é pesquisar o título no ambiente indicado, verificar regras e estado da partida, "
            "selecionar um adaptador compatível e pedir autorização explícita antes de controlar o jogo. "
            "A execução ainda não está disponível porque os adaptadores de tela, entrada e plataforma "
            "não foram implementados."
        ),
        "steps": [
            first_step,
            "Inspecionar regras, interface e estado atual da partida.",
            "Selecionar um agente de estratégia compatível com o gênero.",
            "Solicitar permissão antes de enviar comandos ou entradas.",
            "Executar ações permitidas e avaliar o resultado.",
        ],
        "requires_user_approval": True,
        "adapter_available": False,
        "parsed": parsed,
        "policy": "No anti-cheat bypass, access-control bypass, or unauthorized account control.",
    }
