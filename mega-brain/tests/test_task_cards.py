import unittest
from runtime.task_cards import TaskCard

class TaskCardTests(unittest.TestCase):
    def test_valid_card(self):
        TaskCard("r1", "Researcher", "Check docs", ("API version",), ("Use primary docs",), "Findings", "Claims cited").validate()
    def test_missing_objective_rejected(self):
        with self.assertRaises(ValueError):
            TaskCard("r1", "Researcher", "", (), (), "Findings", "Claims cited").validate()

if __name__ == "__main__": unittest.main()
