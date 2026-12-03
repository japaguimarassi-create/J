import json
import sys
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))
from validate_lore import ValidationError, validate_lore, validate_timelines


class LoreValidationTests(unittest.TestCase):
    def test_original_content_requires_original_continuity(self):
        payload = {"schema_version": 1, "entries": [{
            "id": "bad_variant", "kind": "story_variant", "title": "Hypothetical",
            "continuity": "manga", "canon_status": "original_project_content",
            "review_status": "approved_as_hypothesis", "summary": "Hypothetical",
            "sources": []
        }]}
        with self.assertRaises(ValidationError):
            validate_lore(payload)

    def test_valid_sample_lore(self):
        payload = json.loads((ROOT / "data/lore/entries.json").read_text(encoding="utf-8"))
        self.assertEqual(validate_lore(payload), 2)


class TimelineValidationTests(unittest.TestCase):
    def test_valid_sample_timelines_and_inherited_prerequisite(self):
        payload = json.loads((ROOT / "data/timelines/branches.json").read_text(encoding="utf-8"))
        self.assertEqual(validate_timelines(payload), 2)

    def test_missing_dependency_is_rejected(self):
        payload = {"schema_version": 1, "timelines": [{
            "id": "main", "continuity": "original_project", "parent_timeline": None,
            "status": "prototype", "events": [{
                "id": "event_a", "requires": ["missing_event"], "sets_flags": []
            }]
        }]}
        with self.assertRaises(ValidationError):
            validate_timelines(payload)

    def test_dependency_cycle_is_rejected(self):
        payload = {"schema_version": 1, "timelines": [{
            "id": "main", "continuity": "original_project", "parent_timeline": None,
            "status": "prototype", "events": [
                {"id": "event_a", "requires": ["event_b"], "sets_flags": []},
                {"id": "event_b", "requires": ["event_a"], "sets_flags": []}
            ]
        }]}
        with self.assertRaises(ValidationError):
            validate_timelines(payload)

    def test_parent_timeline_cycle_is_rejected(self):
        payload = {"schema_version": 1, "timelines": [
            {"id": "timeline_a", "continuity": "original_project", "parent_timeline": "timeline_b", "status": "prototype", "events": []},
            {"id": "timeline_b", "continuity": "original_project", "parent_timeline": "timeline_a", "status": "hypothetical", "events": []}
        ]}
        with self.assertRaises(ValidationError):
            validate_timelines(payload)


if __name__ == "__main__":
    unittest.main()
