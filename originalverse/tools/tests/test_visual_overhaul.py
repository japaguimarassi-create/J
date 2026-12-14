import hashlib
import json
import sys
import tempfile
import unittest
import zipfile
from pathlib import Path

from PIL import Image

TOOLS = Path(__file__).resolve().parents[1]
ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(TOOLS))

from asset_catalog import NPC_ARCHETYPES
from generate_resource_pack import generate_resource_pack
from visual_overhaul import apply_visual_overhaul

class VisualOverhaulTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        root = Path(self.temp.name)
        self.pack = root / "pack"
        self.mod = root / "mod"
        self.archive = root / "OriginalVerse-Resource-Pack.zip"

    def tearDown(self):
        self.temp.cleanup()

    def test_hd_entity_atlases_are_generated_and_embedded(self):
        generate_resource_pack(self.pack, self.mod, self.archive)
        apply_visual_overhaul(self.pack, self.mod, self.archive, ROOT / "data" / "catalogs")
        creature_files = sorted((self.pack / "assets/originalverse/textures/entity/creature").glob("*.png"))
        npc_files = sorted((self.pack / "assets/originalverse/textures/entity/npc").glob("*.png"))
        self.assertEqual(len(creature_files), 24)
        self.assertEqual(len(npc_files), sum(len(items) for items in NPC_ARCHETYPES.values()))
        for path in creature_files + npc_files:
            with Image.open(path) as image:
                self.assertEqual(image.size, (128, 128), path.name)
            mod_path = self.mod / "assets/originalverse/textures/entity" / path.parent.name / path.name
            self.assertTrue(mod_path.is_file(), path.name)
            with Image.open(mod_path) as image:
                self.assertEqual(image.size, (128, 128), path.name)

    def test_each_creature_and_npc_variant_has_distinct_artwork(self):
        generate_resource_pack(self.pack, self.mod, self.archive)
        apply_visual_overhaul(self.pack, self.mod, self.archive, ROOT / "data" / "catalogs")
        for folder in ("creature", "npc"):
            files = list((self.pack / "assets/originalverse/textures/entity" / folder).glob("*.png"))
            hashes = {hashlib.sha256(path.read_bytes()).hexdigest() for path in files}
            self.assertEqual(len(hashes), len(files), folder)

    def test_manifest_and_archive_match_generated_content(self):
        generate_resource_pack(self.pack, self.mod, self.archive)
        apply_visual_overhaul(self.pack, self.mod, self.archive, ROOT / "data" / "catalogs")
        manifest = json.loads((self.pack / "visual_manifest.json").read_text(encoding="utf-8"))
        self.assertEqual(manifest["texture_size"], [128, 128])
        self.assertEqual(manifest["npc_atlases"], 80)
        self.assertEqual(manifest["creature_atlases"], 24)
        self.assertIn("head", manifest["npc_uv_regions"])
        self.assertIn("shell", manifest["creature_uv_regions"])
        with zipfile.ZipFile(self.archive) as archive:
            names = set(archive.namelist())
        self.assertIn("visual_manifest.json", names)
        self.assertIn("assets/originalverse/textures/entity/creature/void_sentinel.png", names)
        self.assertIn("assets/originalverse/textures/entity/npc/crimson_curse_regent_sovereign.png", names)

    def test_player_skins_keep_their_legacy_layout(self):
        generate_resource_pack(self.pack, self.mod, self.archive)
        apply_visual_overhaul(self.pack, self.mod, self.archive, ROOT / "data" / "catalogs")
        player = self.pack / "assets/originalverse/textures/entity/player/human_frontier.png"
        with Image.open(player) as image:
            self.assertEqual(image.size, (64, 64))

if __name__ == "__main__":
    unittest.main()
