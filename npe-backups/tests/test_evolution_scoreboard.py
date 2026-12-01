import json
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

TOOLS = Path(__file__).resolve().parents[1] / "tools"
TOOL = TOOLS / "evolution_scoreboard.py"
sys.path.insert(0, str(TOOLS))
import evolution_scoreboard


class EvolutionScoreboardTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.root = Path(self.temp.name)
        self.input = self.root / "answers.jsonl"
        self.ranking = self.root / "ranking.json"
        self.next_plan = self.root / "next.json"

    def tearDown(self):
        self.temp.cleanup()

    def run_tool(self, *args):
        return subprocess.run(
            [sys.executable, str(TOOL), *map(str, args)],
            capture_output=True,
            text=True,
            check=False,
        )

    def write_answers(self, candidate_count=8, question_count=3):
        rows = []
        for variant, prefix in (("conversation", "C"), ("programming", "P"), ("reasoning", "R")):
            for agent in range(1, candidate_count + 1):
                for question in range(1, question_count + 1):
                    rows.append({
                        "variant": variant,
                        "generation": 1,
                        "agent_id": f"{prefix}-{agent:03d}",
                        "question_id": f"q-{question:04d}",
                        "rating": 10 if agent == 1 else 7 if agent % 2 else 5,
                        "objective_pass": agent != candidate_count,
                        "difficulty": "foundation",
                    })
        self.input.write_text("".join(json.dumps(row) + "\n" for row in rows), encoding="utf-8")

    def test_balanced_scoring_and_exact_user_increment(self):
        self.write_answers()
        ranking = evolution_scoreboard.score_records(evolution_scoreboard.load_jsonl(self.input), 8)
        winner = ranking["variants"]["conversation"]["ranking"][0]
        self.assertEqual(winner["agent_id"], "C-001")
        self.assertEqual(winner["official_score"], 0.003)
        self.assertEqual(winner["questions_answered"], 3)

    def test_expected_cumulative_question_count_is_enforced(self):
        self.write_answers(candidate_count=8, question_count=5)
        rows = evolution_scoreboard.load_jsonl(self.input)
        valid = evolution_scoreboard.score_records(rows, expected_candidates=8, expected_questions=5)
        self.assertEqual(valid["variants"]["conversation"]["question_count_per_candidate"], 5)
        with self.assertRaisesRegex(ValueError, "expected 6 cumulative questions"):
            evolution_scoreboard.score_records(rows, expected_candidates=8, expected_questions=6)

    def test_unbalanced_exam_is_rejected(self):
        self.write_answers()
        rows = evolution_scoreboard.load_jsonl(self.input)
        rows.pop()
        with self.assertRaises(ValueError):
            evolution_scoreboard.score_records(rows)

    def test_duplicate_question_is_rejected(self):
        self.write_answers()
        rows = evolution_scoreboard.load_jsonl(self.input)
        rows.append(dict(rows[0]))
        with self.assertRaises(ValueError):
            evolution_scoreboard.score_records(rows)

    def test_three_judge_median_is_used(self):
        rating = evolution_scoreboard.normalized_rating({"ratings": [10, 4, 8]})
        self.assertEqual(rating, 8.0)

    def test_initial_population_is_192_and_reproducible(self):
        first = self.run_tool("plan-initial", "--output", self.root / "initial-one.json", "--seed", "123")
        second = self.run_tool("plan-initial", "--output", self.root / "initial-two.json", "--seed", "123")
        self.assertEqual(first.returncode, 0, first.stderr)
        self.assertEqual(second.returncode, 0, second.stderr)
        one = json.loads((self.root / "initial-one.json").read_text(encoding="utf-8"))
        two = json.loads((self.root / "initial-two.json").read_text(encoding="utf-8"))
        self.assertEqual(one, two)
        self.assertEqual(one["total_candidates"], 192)
        for variant in ("conversation", "programming", "reasoning"):
            self.assertEqual(len(one["variants"][variant]), 64)
            self.assertTrue(all(item["parent_ids"] == [] for item in one["variants"][variant]))

    def test_next_generation_rejects_incomplete_final_exams(self):
        self.write_answers(candidate_count=8, question_count=100)
        ranking = evolution_scoreboard.score_records(evolution_scoreboard.load_jsonl(self.input))
        evolution_scoreboard.atomic_json(self.ranking, ranking)
        planned = self.run_tool("plan-next", "--ranking", self.ranking, "--output", self.next_plan, "--seed", "2026")
        self.assertNotEqual(planned.returncode, 0)
        self.assertIn("1,000 questions", planned.stderr)

    def test_survivor_selection_and_next_population_are_exact(self):
        self.write_answers(candidate_count=8, question_count=1000)
        ranking = evolution_scoreboard.score_records(evolution_scoreboard.load_jsonl(self.input))
        evolution_scoreboard.atomic_json(self.ranking, ranking)
        selection = self.run_tool("select", "--ranking", self.ranking, "--survivors", "8", "--output", self.root / "selected.json")
        self.assertEqual(selection.returncode, 0, selection.stderr)

        planned = self.run_tool("plan-next", "--ranking", self.ranking, "--output", self.next_plan, "--seed", "20261201")
        self.assertEqual(planned.returncode, 0, planned.stderr)
        payload = json.loads(self.next_plan.read_text(encoding="utf-8"))
        self.assertEqual(payload["total_candidates"], 192)
        for variant in ("conversation", "programming", "reasoning"):
            self.assertEqual(len(payload["variants"][variant]), 64)
            operations = [item["operation"] for item in payload["variants"][variant]]
            self.assertEqual(operations.count("elite_carryover"), 8)
            self.assertEqual(operations.count("crossover"), 32)
            self.assertEqual(operations.count("mutation"), 16)
            self.assertEqual(operations.count("fresh_adapter"), 8)

    def test_plan_is_deterministic_for_same_seed(self):
        self.write_answers(candidate_count=8, question_count=1000)
        ranking = evolution_scoreboard.score_records(evolution_scoreboard.load_jsonl(self.input))
        evolution_scoreboard.atomic_json(self.ranking, ranking)
        one = self.run_tool("plan-next", "--ranking", self.ranking, "--output", self.root / "one.json", "--seed", "7")
        two = self.run_tool("plan-next", "--ranking", self.ranking, "--output", self.root / "two.json", "--seed", "7")
        self.assertEqual(one.returncode, 0, one.stderr)
        self.assertEqual(two.returncode, 0, two.stderr)
        self.assertEqual(
            json.loads((self.root / "one.json").read_text(encoding="utf-8")),
            json.loads((self.root / "two.json").read_text(encoding="utf-8")),
        )


if __name__ == "__main__":
    unittest.main(verbosity=2)
