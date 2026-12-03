import sys
import unittest
from pathlib import Path


TOOLKIT_ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(TOOLKIT_ROOT / "tools"))

from validate_gameplay import validate_project


PROJECT_ROOT = TOOLKIT_ROOT.parent / "Game"


class GameplayStructureTests(unittest.TestCase):
    def test_required_gameplay_components_and_links(self):
        self.assertEqual(validate_project(PROJECT_ROOT), [])

    def test_mobile_input_and_camera_are_connected(self):
        input_source = (PROJECT_ROOT / "Assets/Scripts/Runtime/Player/MobileInputReader.cs").read_text(encoding="utf-8")
        player_source = (PROJECT_ROOT / "Assets/Scripts/Runtime/Player/MobilePlayerController.cs").read_text(encoding="utf-8")
        camera_source = (PROJECT_ROOT / "Assets/Scripts/Runtime/Player/CameraFollow.cs").read_text(encoding="utf-8")
        self.assertIn("LookDelta", input_source)
        self.assertIn("cameraFollow.AddLook(input.LookDelta)", player_source)
        self.assertIn("public void AddLook", camera_source)

    def test_mission_completion_is_saved(self):
        mission_source = (PROJECT_ROOT / "Assets/Scripts/Runtime/Gameplay/MissionDirector.cs").read_text(encoding="utf-8")
        save_source = (PROJECT_ROOT / "Assets/Scripts/Runtime/Gameplay/PlayerSaveController.cs").read_text(encoding="utf-8")
        self.assertIn("MissionCompleted?.Invoke()", mission_source)
        self.assertIn("mission.MissionCompleted += HandleMissionCompleted", save_source)
        self.assertIn("TimelineSaveService.Save", mission_source)

    def test_generated_character_is_loaded_with_a_fallback(self):
        bootstrap = (PROJECT_ROOT / "Assets/Scripts/Runtime/Bootstrap/GameBootstrap.cs").read_text(encoding="utf-8")
        postprocessor = (PROJECT_ROOT / "Assets/Editor/FracturedFighterAssetPostprocessor.cs").read_text(encoding="utf-8")
        manifest = (PROJECT_ROOT / "Packages/manifest.json").read_text(encoding="utf-8")
        self.assertIn('Resources.Load<GameObject>("FracturedFighter")', bootstrap)
        self.assertIn("TemporaryCharacterVisual", bootstrap)
        self.assertIn("FracturedFighter.glb", postprocessor)
        self.assertIn("SaveAsPrefabAsset", postprocessor)
        self.assertIn('"com.unity.cloud.gltfast": "6.21.0"', manifest)

    def test_mission_choice_creates_persistent_timeline_forks(self):
        mission_source = (PROJECT_ROOT / "Assets/Scripts/Runtime/Gameplay/MissionDirector.cs").read_text(encoding="utf-8")
        self.assertIn("timeline.Fork", mission_source)
        self.assertIn("PlayerPrefs.SetString", mission_source)
        self.assertIn("protect-survivors", mission_source)
        self.assertIn("pursue-raiders", mission_source)
        self.assertIn("first_contact_aftermath_choice", mission_source)


if __name__ == "__main__":
    unittest.main()
