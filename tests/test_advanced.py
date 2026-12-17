import random
import unittest
from collections import Counter

from morse256.advanced_benchmark import (
    GENERATORS,
    QUESTION_COUNT,
    ROUND_COUNT,
    TOPICS,
    VARIANT_COUNT,
    build_epoch_tasks,
    make_task,
    selected_variant,
)


class AdvancedBenchmarkTests(unittest.TestCase):
    def test_exact_question_and_variant_plan(self):
        self.assertEqual(QUESTION_COUNT, 5000)
        self.assertEqual(VARIANT_COUNT, 25)
        self.assertEqual(ROUND_COUNT, 250)
        self.assertGreaterEqual(len(TOPICS), 50)

    def test_all_topic_generators_exist(self):
        for domain, generator_name in TOPICS:
            self.assertIn(generator_name, GENERATORS, msg=domain)

    def test_every_generator_returns_valid_text(self):
        for name, generator in GENERATORS.items():
            prompt, answer = generator(random.Random(20261217))
            self.assertIsInstance(prompt, str, msg=name)
            self.assertIsInstance(answer, str, msg=name)
            self.assertTrue(prompt.strip(), msg=name)
            self.assertTrue(answer.strip(), msg=name)

    def test_one_epoch_contains_exactly_5000_unique_questions(self):
        tasks = build_epoch_tasks(seed=8817, epoch=0, question_count=5000)
        self.assertEqual(len(tasks), 5000)
        self.assertEqual(len({task.question_id for task in tasks}), 5000)
        self.assertEqual(len({task.task_id for task in tasks}), 5000)
        self.assertTrue(all(task.difficulty == "extra-hard" for task in tasks))
        self.assertTrue(all(task.variant in range(1, 26) for task in tasks))

    def test_topic_distribution_is_balanced(self):
        tasks = build_epoch_tasks(seed=91, epoch=3, question_count=5000)
        counts = Counter(task.domain for task in tasks)
        self.assertEqual(set(counts), {name for name, _ in TOPICS})
        self.assertLessEqual(max(counts.values()) - min(counts.values()), 1)

    def test_seed_reproduces_the_same_randomized_epoch(self):
        first = build_epoch_tasks(seed=123456, epoch=4, question_count=250)
        second = build_epoch_tasks(seed=123456, epoch=4, question_count=250)
        self.assertEqual(first, second)

    def test_different_seeds_change_the_selected_tasks(self):
        first = build_epoch_tasks(seed=123, epoch=2, question_count=100)
        second = build_epoch_tasks(seed=456, epoch=2, question_count=100)
        self.assertNotEqual(first, second)

    def test_each_question_cycles_through_all_25_variants(self):
        question_id = 17
        variants = {selected_variant(9981, question_id, epoch) for epoch in range(25)}
        self.assertEqual(variants, set(range(25)))

    def test_250_rounds_reuse_each_of_25_variants_exactly_ten_times(self):
        question_id = 17
        chosen = [selected_variant(9981, question_id, round_index) for round_index in range(ROUND_COUNT)]
        counts = Counter(chosen)
        self.assertEqual(set(counts), set(range(VARIANT_COUNT)))
        self.assertEqual(set(counts.values()), {10})

    def test_question_order_is_randomized_between_passes(self):
        first = [task.question_id for task in build_epoch_tasks(901, 0, 200)]
        second = [task.question_id for task in build_epoch_tasks(901, 1, 200)]
        self.assertNotEqual(first, second)
        self.assertEqual(set(first), set(second))

    def test_variant_changes_underlying_problem(self):
        domain = next(item for item in TOPICS if item[1] == "modular")
        variants = [make_task(742, 3, variant, domain) for variant in range(25)]
        self.assertEqual(len({task.task_id for task in variants}), 25)
        self.assertGreater(len({task.prompt for task in variants}), 20)
        self.assertGreater(len({task.answer for task in variants}), 20)

    def test_code_and_reasoning_families_receive_distinct_variants(self):
        for generator_name in ("python_code", "cpp_code", "java_code", "debugging", "logic", "linguistics", "literature"):
            domain = next(item for item in TOPICS if item[1] == generator_name)
            variants = [make_task(2035, 29, variant, domain) for variant in range(250)]
            self.assertGreater(len({task.prompt for task in variants}), 20, msg=generator_name)


if __name__ == "__main__":
    unittest.main()
