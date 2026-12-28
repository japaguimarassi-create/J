import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

class PackageTests(unittest.TestCase):
    def test_skill_frontmatter_and_sections(self):
        content = (ROOT / "skills/mega-brain/SKILL.md").read_text(encoding="utf-8")
        self.assertTrue(content.startswith("---\nname: mega-brain\n"))
        self.assertIn("Activation gate", content)
        self.assertIn("Internal agent system", content)

    def test_portable_adapters_exist(self):
        self.assertTrue((ROOT / "adapters/chatgpt/MEGA_BRAIN_INSTRUCTIONS.md").is_file())
        self.assertTrue((ROOT / "adapters/generic/MEGA_BRAIN_SYSTEM_PROMPT.md").is_file())

    def test_agents_are_internal_roles(self):
        content = (ROOT / "spec/AGENT_PROTOCOL.md").read_text(encoding="utf-8").lower()
        self.assertIn("same ai instance", content)
        self.assertIn("genuinely separate subagent", content)

if __name__ == "__main__":
    unittest.main()
