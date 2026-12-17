from flyer.agents.games import parse_game_request, create_game_plan
from flyer.training.pipeline import training_overview


def test_parse_game_without_platform():
    parsed = parse_game_request("quero que você jogue xadrez")
    assert parsed["game"] == "xadrez"
    assert parsed["platform"] is None


def test_parse_game_with_platform():
    parsed = parse_game_request("quero jogar xadrez em Steam")
    assert parsed["game"] == "xadrez"
    assert parsed["platform"] == "Steam"


def test_game_plan_never_claims_execution():
    plan = create_game_plan("jogue damas")
    assert plan["ready"] is False
    assert plan["adapter_available"] is False
    assert plan["requires_user_approval"] is True


def test_training_is_blocked_without_verified_teacher(monkeypatch):
    monkeypatch.delenv("MORSE256_TRAINING_STATUS", raising=False)
    monkeypatch.delenv("MORSE256_VALIDATION_REPORT", raising=False)
    overview = training_overview()
    assert overview["training_started"] is False
    assert overview["stages"][0]["state"] == "blocked_waiting_for_teacher"
    assert all(stage["state"] == "blocked_pending_previous_stage" for stage in overview["stages"][1:])
