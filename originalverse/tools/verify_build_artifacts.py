import gzip
import json
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def verify():
    jars = sorted((ROOT / "build" / "libs").glob("*.jar"))
    if not jars:
        raise SystemExit("No mod JAR was produced")
    jar = jars[-1]
    pack = ROOT / "build" / "distributions" / "OriginalVerse-Resource-Pack-0.3.0.zip"
    if not pack.is_file():
        raise SystemExit("Standard resource pack was not produced")

    with zipfile.ZipFile(jar) as archive:
        names = set(archive.namelist())
        required = {
            "data/originalverse/forge/biome_modifier",
            "data/originalverse/worldgen/structure",
            "data/originalverse/worldgen/template_pool",
            "data/originalverse/worldgen/structure_set",
            "data/originalverse/structures"
        }
        for folder in required:
            if not any(name.startswith(folder + "/") for name in names):
                raise SystemExit(f"Missing generated runtime folder: {folder}")
        modifiers = sorted(name for name in names if name.startswith("data/originalverse/forge/biome_modifier/") and name.endswith(".json"))
        structures = sorted(name for name in names if name.startswith("data/originalverse/worldgen/structure/") and name.endswith(".json"))
        pools = sorted(name for name in names if name.startswith("data/originalverse/worldgen/template_pool/") and name.endswith(".json"))
        sets = sorted(name for name in names if name.startswith("data/originalverse/worldgen/structure_set/") and name.endswith(".json"))
        templates = sorted(name for name in names if name.startswith("data/originalverse/structures/") and name.endswith(".nbt"))
        creature_models = [name for name in names if name.startswith("assets/originalverse/geo/entity/creature/") and name.endswith(".geo.json") and "/families/" not in name]
        npc_models = [name for name in names if name.startswith("assets/originalverse/geo/entity/npc/") and name.endswith(".geo.json") and "/roles/" not in name]
        if (len(modifiers), len(structures), len(pools), len(sets), len(templates)) != (9, 4, 4, 4, 4):
            raise SystemExit(f"Unexpected worldgen resources: modifiers={len(modifiers)}, structures={len(structures)}, pools={len(pools)}, sets={len(sets)}, templates={len(templates)}")
        if (len(creature_models), len(npc_models)) != (24, 20):
            raise SystemExit(f"Unexpected GeckoLib model count: creatures={len(creature_models)}, npcs={len(npc_models)}")
        for name in modifiers + structures + pools + sets:
            json.loads(archive.read(name).decode("utf-8"))
        for name in templates:
            raw = gzip.decompress(archive.read(name))
            if not raw.startswith(bytes.fromhex("0a0000")):
                raise SystemExit(f"Invalid NBT compound root: {name}")

    with zipfile.ZipFile(pack) as archive:
        names = set(archive.namelist())
        if "pack.mcmeta" not in names or "pack.png" not in names:
            raise SystemExit("Resource pack metadata or icon missing")
        textures = [name for name in names if name.startswith("assets/originalverse/textures/") and name.endswith(".png")]
        if len(textures) != 320:
            raise SystemExit(f"Expected 320 texture PNGs, found {len(textures)}")

    print(f"Verified {jar.name}: 9 biome modifiers, 4 Jigsaw structures, 4 pools, 4 structure sets, 4 NBT templates, 44 GeckoLib models.")
    print(f"Verified resource pack: {len(textures)} texture PNGs.")


if __name__ == "__main__":
    verify()
