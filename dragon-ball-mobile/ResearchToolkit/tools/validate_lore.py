#!/usr/bin/env python3
from __future__ import annotations

import argparse
import json
import re
import sys
from pathlib import Path
from urllib.parse import urlparse

ID_PATTERN = re.compile(r"^[a-z0-9][a-z0-9_]*$")
CANON_STATUSES = {
    "explicitly_established", "adaptation_specific", "official_supplementary",
    "game_only_continuity", "fan_interpretation", "original_project_content", "unverified"
}
REVIEW_STATUSES = {"needs_review", "reviewed", "approved_as_hypothesis"}
TIMELINE_STATUSES = {"prototype", "hypothetical", "approved", "archived"}


class ValidationError(Exception):
    pass


def read_json(path: Path) -> dict:
    try:
        value = json.loads(path.read_text(encoding="utf-8"))
    except FileNotFoundError as exc:
        raise ValidationError(f"File not found: {path}") from exc
    except json.JSONDecodeError as exc:
        raise ValidationError(f"Invalid JSON in {path}: {exc}") from exc
    if not isinstance(value, dict):
        raise ValidationError(f"Root of {path} must be an object")
    return value


def require_text(value: object, label: str) -> str:
    if not isinstance(value, str) or not value.strip():
        raise ValidationError(f"{label} must be a non-empty string")
    return value


def validate_lore(data: dict) -> int:
    if data.get("schema_version") != 1:
        raise ValidationError("lore schema_version must be 1")
    entries = data.get("entries")
    if not isinstance(entries, list):
        raise ValidationError("lore entries must be an array")

    seen = set()
    for index, entry in enumerate(entries):
        label = f"lore.entries[{index}]"
        if not isinstance(entry, dict):
            raise ValidationError(f"{label} must be an object")
        entry_id = require_text(entry.get("id"), f"{label}.id")
        if not ID_PATTERN.fullmatch(entry_id):
            raise ValidationError(f"{label}.id has invalid format")
        if entry_id in seen:
            raise ValidationError(f"duplicate lore id: {entry_id}")
        seen.add(entry_id)

        for field in ("kind", "title", "continuity", "summary"):
            require_text(entry.get(field), f"{label}.{field}")
        if entry.get("canon_status") not in CANON_STATUSES:
            raise ValidationError(f"{label}.canon_status is not an allowed status")
        if entry.get("review_status") not in REVIEW_STATUSES:
            raise ValidationError(f"{label}.review_status is not an allowed status")

        sources = entry.get("sources")
        if not isinstance(sources, list):
            raise ValidationError(f"{label}.sources must be an array")
        for source_index, source in enumerate(sources):
            source_label = f"{label}.sources[{source_index}]"
            if not isinstance(source, dict):
                raise ValidationError(f"{source_label} must be an object")
            url = require_text(source.get("url"), f"{source_label}.url")
            parsed = urlparse(url)
            if parsed.scheme != "https" or not parsed.netloc:
                raise ValidationError(f"{source_label}.url must be an HTTPS URL")
            require_text(source.get("source_type"), f"{source_label}.source_type")

        if entry.get("canon_status") == "original_project_content" and entry.get("continuity") != "original_project":
            raise ValidationError(f"{label}: original_project_content must use original_project continuity")
    return len(entries)


def validate_timelines(data: dict) -> int:
    if data.get("schema_version") != 1:
        raise ValidationError("timeline schema_version must be 1")
    timelines = data.get("timelines")
    if not isinstance(timelines, list):
        raise ValidationError("timelines must be an array")

    timeline_by_id = {}
    own_events = {}
    for index, timeline in enumerate(timelines):
        label = f"timelines[{index}]"
        if not isinstance(timeline, dict):
            raise ValidationError(f"{label} must be an object")
        timeline_id = require_text(timeline.get("id"), f"{label}.id")
        if not ID_PATTERN.fullmatch(timeline_id):
            raise ValidationError(f"{label}.id has invalid format")
        if timeline_id in timeline_by_id:
            raise ValidationError(f"duplicate timeline id: {timeline_id}")
        require_text(timeline.get("continuity"), f"{label}.continuity")
        if timeline.get("status") not in TIMELINE_STATUSES:
            raise ValidationError(f"{label}.status is not an allowed status")
        if not isinstance(timeline.get("events"), list):
            raise ValidationError(f"{label}.events must be an array")

        event_map = {}
        for event_index, event in enumerate(timeline["events"]):
            event_label = f"timeline {timeline_id}.events[{event_index}]"
            if not isinstance(event, dict):
                raise ValidationError(f"{event_label} must be an object")
            event_id = require_text(event.get("id"), f"{event_label}.id")
            if not ID_PATTERN.fullmatch(event_id):
                raise ValidationError(f"{event_label}.id has invalid format")
            if event_id in event_map:
                raise ValidationError(f"duplicate event id {event_id} in {timeline_id}")
            for field in ("requires", "sets_flags"):
                if not isinstance(event.get(field), list) or any(not isinstance(x, str) or not x for x in event[field]):
                    raise ValidationError(f"{event_label}.{field} must be an array of non-empty strings")
            event_map[event_id] = event

        timeline_by_id[timeline_id] = timeline
        own_events[timeline_id] = event_map

    parent_visiting = set()
    parent_visited = set()

    def visit_parent(timeline_id):
        if timeline_id in parent_visiting:
            raise ValidationError(f"timeline parent cycle detected at {timeline_id}")
        if timeline_id in parent_visited:
            return
        parent_visiting.add(timeline_id)
        parent = timeline_by_id[timeline_id].get("parent_timeline")
        if parent is not None:
            if parent not in timeline_by_id:
                raise ValidationError(f"timeline {timeline_id} references missing parent {parent}")
            visit_parent(parent)
        parent_visiting.remove(timeline_id)
        parent_visited.add(timeline_id)

    for timeline_id in timeline_by_id:
        visit_parent(timeline_id)

    effective_cache = {}

    def effective_events(timeline_id):
        if timeline_id in effective_cache:
            return effective_cache[timeline_id]
        parent = timeline_by_id[timeline_id].get("parent_timeline")
        inherited = effective_events(parent).copy() if parent is not None else {}
        collisions = set(inherited).intersection(own_events[timeline_id])
        if collisions:
            raise ValidationError(
                f"timeline {timeline_id} redeclares inherited event IDs: {', '.join(sorted(collisions))}"
            )
        inherited.update(own_events[timeline_id])
        effective_cache[timeline_id] = inherited
        return inherited

    for timeline_id in timeline_by_id:
        event_map = effective_events(timeline_id)
        for event_id, event in event_map.items():
            missing = [dep for dep in event["requires"] if dep not in event_map]
            if missing:
                raise ValidationError(f"event {event_id} references missing prerequisites: {', '.join(missing)}")

        visiting = set()
        visited = set()

        def visit_event(event_id):
            if event_id in visiting:
                raise ValidationError(f"dependency cycle detected in {timeline_id} at {event_id}")
            if event_id in visited:
                return
            visiting.add(event_id)
            for dependency in event_map[event_id]["requires"]:
                visit_event(dependency)
            visiting.remove(event_id)
            visited.add(event_id)

        for event_id in event_map:
            visit_event(event_id)

    return len(timeline_by_id)


def main() -> int:
    parser = argparse.ArgumentParser(description="Validate lore and alternate timeline data.")
    parser.add_argument("--lore", type=Path, required=True)
    parser.add_argument("--timelines", type=Path, required=True)
    args = parser.parse_args()
    try:
        lore_count = validate_lore(read_json(args.lore))
        timeline_count = validate_timelines(read_json(args.timelines))
    except ValidationError as exc:
        print(f"VALIDATION FAILED: {exc}", file=sys.stderr)
        return 1
    print(f"VALIDATION PASSED: {lore_count} lore entries; {timeline_count} timelines.")
    print("No duplicate IDs, missing dependencies or dependency cycles were found.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
