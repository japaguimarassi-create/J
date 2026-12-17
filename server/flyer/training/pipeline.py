from __future__ import annotations

import hashlib
import json
import os
import re
from pathlib import Path
from typing import Any


STAGES = (
    {"id": "morse", "name": "Morse distillation", "depends_on": None},
    {"id": "binary", "name": "Binary representation", "depends_on": "morse"},
    {"id": "multilingual", "name": "55+ language training", "depends_on": "binary"},
    {"id": "reinforcement", "name": "Reinforcement learning in games", "depends_on": "multilingual"},
)


def _teacher_report_path() -> Path | None:
    value = os.getenv("MORSE256_VALIDATION_REPORT")
    return Path(value).expanduser() if value else None


def validate_teacher_report(path: Path | None = None) -> dict[str, Any]:
    if os.getenv("MORSE256_TRAINING_STATUS", "").lower() != "completed":
        return {"valid": False, "reason": "Morse-256 training has not been explicitly marked completed."}

    report_path = path or _teacher_report_path()
    if report_path is None or not report_path.is_file():
        return {"valid": False, "reason": "A validation report for the completed Morse-256 artifact is required."}

    try:
        report = json.loads(report_path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as error:
        return {"valid": False, "reason": f"Could not read teacher report: {error}"}

    fingerprint = report.get("artifact_sha256", "")
    checks = report.get("checks", {})
    if report.get("status") != "passed":
        return {"valid": False, "reason": "Teacher report status is not passed."}
    if not isinstance(fingerprint, str) or not re.fullmatch(r"[a-fA-F0-9]{64}", fingerprint):
        return {"valid": False, "reason": "Teacher artifact SHA-256 fingerprint is missing or invalid."}
    if not isinstance(checks, dict) or checks.get("failed") != 0:
        return {"valid": False, "reason": "Teacher report must confirm zero failed checks."}
    if not report.get("model_version") or not isinstance(report.get("evaluation"), dict):
        return {"valid": False, "reason": "Model version and evaluation metadata are required."}

    actual_hash = report.get("report_sha256")
    if actual_hash is not None:
        payload = dict(report)
        payload.pop("report_sha256", None)
        canonical = json.dumps(payload, sort_keys=True, separators=(",", ":")).encode("utf-8")
        expected_hash = hashlib.sha256(canonical).hexdigest()
        if actual_hash != expected_hash:
            return {"valid": False, "reason": "Teacher report integrity hash does not match."}

    return {
        "valid": True,
        "reason": "Teacher artifact report passed structural validation.",
        "model_version": report["model_version"],
        "artifact_sha256": fingerprint.lower(),
        "evaluation": report["evaluation"],
    }


def training_overview() -> dict[str, Any]:
    teacher = validate_teacher_report()
    stages = []
    for index, stage in enumerate(STAGES):
        if index == 0:
            state = "ready_for_review" if teacher["valid"] else "blocked_waiting_for_teacher"
        else:
            state = "blocked_pending_previous_stage"
        stages.append({**stage, "state": state})

    return {
        "teacher": teacher,
        "stages": stages,
        "training_started": False,
        "note": "A valid teacher report unlocks review, not automatic training.",
    }
