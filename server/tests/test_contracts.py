import hashlib
import hmac
import json

from flyer.agents.games import parse_game_request, create_game_plan
from flyer.training.pipeline import training_overview, validate_teacher_report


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
    monkeypatch.delenv("MORSE256_ARTIFACT_PATH", raising=False)
    overview = training_overview()
    assert overview["training_started"] is False
    assert overview["stages"][0]["state"] == "blocked_waiting_for_teacher"
    assert all(stage["state"] == "blocked_pending_previous_stage" for stage in overview["stages"][1:])


def write_valid_teacher_report(tmp_path, monkeypatch):
    artifact = tmp_path / "morse256-model.bin"
    artifact.write_bytes(b"verified teacher model fixture")
    payload = {
        "status": "passed",
        "artifact_sha256": hashlib.sha256(artifact.read_bytes()).hexdigest(),
        "model_version": "fixture-1",
        "checks": {"passed": 4, "failed": 0},
        "evaluation": {"loss": 0.01, "accuracy": 0.99}
    }
    report_hash = hashlib.sha256(
        json.dumps(payload, sort_keys=True, separators=(",", ":")).encode("utf-8")
    ).hexdigest()
    report = {**payload, "report_sha256": report_hash}
    report_path = tmp_path / "validation.json"
    report_path.write_text(json.dumps(report), encoding="utf-8")
    monkeypatch.setenv("MORSE256_TRAINING_STATUS", "completed")
    monkeypatch.setenv("MORSE256_VALIDATION_REPORT", str(report_path))
    monkeypatch.setenv("MORSE256_ARTIFACT_PATH", str(artifact))
    return artifact, report_path


def test_teacher_report_requires_real_matching_artifact(tmp_path, monkeypatch):
    write_valid_teacher_report(tmp_path, monkeypatch)
    result = validate_teacher_report()
    assert result["valid"] is True
    assert result["model_version"] == "fixture-1"


def test_teacher_report_rejects_artifact_hash_mismatch(tmp_path, monkeypatch):
    artifact, _ = write_valid_teacher_report(tmp_path, monkeypatch)
    artifact.write_bytes(b"tampered model")
    result = validate_teacher_report()
    assert result["valid"] is False
    assert "does not match" in result["reason"]
