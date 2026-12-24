import json
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

class ArchitectureTests(unittest.TestCase):
    def test_parameter_estimate_matches_spec(self):
        hidden, layers, heads, ffn, vocab, context = 256, 64, 8, 1024, 260, 256
        attention = 3*hidden*hidden + 3*hidden + hidden*hidden + hidden
        feedforward = hidden*ffn + ffn + ffn*hidden + hidden
        norms = 4*hidden
        block = attention + feedforward + norms
        output_dims = [vocab, vocab, 128, 64, 256, 128, 96, 256]
        expected = vocab*hidden + context*hidden + layers*block + 2*hidden + sum(output_dims)*hidden + sum(output_dims)
        self.assertEqual(expected, 51_049_384)
        self.assertEqual(hidden % heads, 0)

    def test_seed_corpus_is_original_text_pairs(self):
        rows = [json.loads(x) for x in (ROOT / "datasets" / "seed.jsonl").read_text(encoding="utf-8").splitlines() if x.strip()]
        self.assertGreaterEqual(len(rows), 5)
        for row in rows:
            self.assertTrue(row["prompt"].strip())
            self.assertTrue(row["response"].strip())
            self.assertEqual(row["source"], "original-synthetic")

if __name__ == "__main__":
    unittest.main()
