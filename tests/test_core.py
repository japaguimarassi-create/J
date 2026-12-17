import unittest

from morse256.codec import decode, encode
from morse256.benchmark import build_tasks


class MorseTests(unittest.TestCase):
    def test_ascii_round_trip(self):
        source = "HELLO WORLD 123!"
        self.assertEqual(decode(encode(source)), source)

    def test_unicode_round_trip(self):
        source = "Olá, Japão! Привет 世界"
        self.assertEqual(decode(encode(source)), source)

    def test_exactly_25_variants_per_family(self):
        tasks = build_tasks()
        families = {}
        for task in tasks:
            families[task.family] = families.get(task.family, 0) + 1
        self.assertEqual(len(tasks), 200)
        self.assertTrue(all(count == 25 for count in families.values()))


if __name__ == "__main__":
    unittest.main()
