import re
import unittest

def parse_activation(message: str):
    lower = message.lower()
    if "mega brain" not in lower:
        return None
    if re.search(r"\b(no máximo|no maximo|maximum|absolute maximum|at its maximum)\b", lower):
        return "MAXIMUM"
    patterns = [
        r"mega\s+brain\s*(?:at\s*)?(\d+(?:[.,]\d+)?\s*%)",
        r"(\d+(?:[.,]\d+)?\s*%)\s*mega\s+brain",
        r"mega\s+brain\s*(?:×|x)\s*(\d+(?:[.,]\d+)?)",
        r"(\d+(?:[.,]\d+)?)\s*(?:×|x)\s*mega\s+brain",
        r"mega\s+brain\s+(\d+(?:[.,]\d+)?)",
    ]
    for pattern in patterns:
        match = re.search(pattern, lower)
        if match:
            return match.group(1).replace(",", ".").replace(" ", "")
    return None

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
