import unittest

from morse256.codec import decode, encode
from morse256.benchmark import build_tasks


class MorseTests(unittest.TestCase):
    def test_ascii_round_trip(self):
        source = "HELLO WORLD 123!"
        self.assertEqual(decode(encode(source)), source)

    def test_unicode_and_case_round_trip(self):
        source = "Olá, Japão! Привет 世界 — lowercase code: def solve(n): return n+1"
        self.assertEqual(decode(encode(source)), source)

    def test_exactly_25_variants_per_family(self):
        tasks = build_tasks()
        families = {}
        for task in tasks:
            families[task.family] = families.get(task.family, 0) + 1
        self.assertEqual(len(tasks), 400)
        self.assertEqual(len(families), 16)
        self.assertTrue(all(count == 25 for count in families.values()))

    def test_task_ids_are_unique(self):
        tasks = build_tasks()
        ids = [task.task_id for task in tasks]
        self.assertEqual(len(ids), len(set(ids)))

    def test_seed_is_reproducible(self):
        first = build_tasks(seed=77)
        second = build_tasks(seed=77)
        self.assertEqual(first, second)


if __name__ == "__main__":
    unittest.main()
