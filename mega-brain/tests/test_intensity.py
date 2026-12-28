import unittest
from runtime.intensity import tier_for

class IntensityTests(unittest.TestCase):
    def test_precision(self): self.assertEqual(tier_for(100).name, "precision")
    def test_advanced(self): self.assertEqual(tier_for(150).name, "advanced")
    def test_deep(self): self.assertEqual(tier_for(250).name, "deep")
    def test_extreme(self): self.assertEqual(tier_for(450).name, "extreme")
    def test_maximum_practical(self): self.assertEqual(tier_for(900).name, "maximum_practical")
    def test_escalation(self): self.assertEqual(tier_for(1500).name, "extreme_escalation")
    def test_max_keyword(self): self.assertEqual(tier_for("MAXIMUM").name, "extreme_escalation")
    def test_negative_rejected(self):
        with self.assertRaises(ValueError): tier_for(-1)

if __name__ == "__main__": unittest.main()
