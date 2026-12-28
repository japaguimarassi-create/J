import unittest
from runtime.activation import parse_activation

class ActivationTests(unittest.TestCase):
    def test_percentage_after_name(self):
        self.assertEqual(parse_activation("Mega Brain 100%"), "100%")
    def test_percentage_before_name(self):
        self.assertEqual(parse_activation("Use 250% Mega Brain"), "250%")
    def test_multiplier(self):
        self.assertEqual(parse_activation("Mega Brain ×500"), "500")
    def test_maximum(self):
        self.assertEqual(parse_activation("Mega Brain no máximo"), "MAXIMUM")
    def test_dormant_without_intensity(self):
        self.assertIsNone(parse_activation("Mega Brain"))
    def test_dormant_for_generic_reasoning(self):
        self.assertIsNone(parse_activation("Think deeply and research this"))
    def test_incidental_phrase_does_not_activate(self):
        self.assertIsNone(parse_activation("This is a mega brain idea"))

if __name__ == "__main__":
    unittest.main()
