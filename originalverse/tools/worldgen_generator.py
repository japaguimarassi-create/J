import gzip
import json
import struct
from pathlib import Path


DATA_VERSION = 3465


def _string(value):
    encoded = value.encode("utf-8")
    return struct.pack(">H", len(encoded)) + encoded


def _named(tag_type, name, payload):
    return bytes([tag_type]) + _string(name) + payload


def _int(value):
    return struct.pack(">i", int(value))


def _double(value):
    return struct.pack(">d", float(value))


def _list(element_type, values, encoder):
    return bytes([element_type]) + _int(len(values)) + b"".join(encoder(value) for value in values)


def _compound(fields):
    return b"".join(_named(tag_type, name, payload) for tag_type, name, payload in fields) + b"\x00"


def _compound_list(values):
    return _list(10, values, lambda value: value)


def _int_list(values):
    return _list(3, values, _int)


def _double_list(values):
    return _list(6, values, _double)


def write_structure(path, size, blocks, entities):
    palette = []
    palette_index = {}
    packed_blocks = []
    for position, block_id in blocks:
        if block_id not in palette_index:
            palette_index[block_id] = len(palette)
            palette.append(block_id)
        packed_blocks.append(_compound([
            (3, "state", _int(palette_index[block_id])),
            (9, "pos", _int_list(position))
        ]))

    palette_entries = [_compound([(8, "Name", _string(block_id))]) for block_id in palette]
    packed_entities = []
    for entity in entities:
        nbt_fields = [(8, "id", _string(entity["id"]))]
        for key, value in entity.get("data", {}).items():
            if isinstance(value, str):
                nbt_fields.append((8, key, _string(value)))
            elif isinstance(value, bool):
                nbt_fields.append((1, key, bytes([1 if value else 0])))
        packed_entities.append(_compound([
            (9, "pos", _double_list(entity["pos"])),
            (9, "blockPos", _int_list(entity["block_pos"])),
            (10, "nbt", _compound(nbt_fields))
        ]))

    root = _compound([
        (3, "DataVersion", _int(DATA_VERSION)),
        (9, "size", _int_list(size)),
        (9, "palette", _compound_list(palette_entries)),
        (9, "blocks", _compound_list(packed_blocks)),
        (9, "entities", _compound_list(packed_entities))
    ])
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("wb") as raw:
        raw.write(gzip.compress(b"\x0a" + _string("") + root, mtime=0))


class Blueprint:
    def __init__(self, width, height, depth):
        self.width = width
        self.height = height
        self.depth = depth
        self.blocks = []
        self.entities = []

    def set(self, x, y, z, block):
        if 0 <= x < self.width and 0 <= y < self.height and 0 <= z < self.depth:
            self.blocks.append(([x, y, z], block))

    def fill(self, x1, y1, z1, x2, y2, z2, block):
        for x in range(x1, x2 + 1):
            for y in range(y1, y2 + 1):
                for z in range(z1, z2 + 1):
                    self.set(x, y, z, block)

    def entity(self, entity_id, identifier, x, y, z):
        self.entities.append({
            "id": entity_id,
            "pos": [x + 0.5, y, z + 0.5],
            "block_pos": [x, y, z],
            "data": {identifier[0]: identifier[1], "PersistenceRequired": True}
        })


def frontier_outpost():
    b = Blueprint(11, 7, 11)
    b.fill(0, 0, 0, 10, 0, 10, "minecraft:spruce_planks")
    b.fill(1, 1, 1, 9, 1, 9, "minecraft:polished_andesite")
    b.fill(1, 2, 1, 9, 4, 1, "minecraft:stone_bricks")
    b.fill(1, 2, 9, 9, 4, 9, "minecraft:stone_bricks")
    b.fill(1, 2, 2, 1, 4, 8, "minecraft:stone_bricks")
    b.fill(9, 2, 2, 9, 4, 8, "minecraft:stone_bricks")
    b.fill(1, 5, 1, 9, 5, 9, "minecraft:spruce_planks")
    b.fill(0, 6, 0, 10, 6, 10, "minecraft:spruce_stairs")
    b.fill(4, 2, 1, 6, 3, 1, "minecraft:air")
    b.fill(5, 2, 9, 5, 3, 9, "minecraft:air")
    for x, z in ((1, 1), (9, 1), (1, 9), (9, 9)):
        b.fill(x, 2, z, x, 5, z, "minecraft:stripped_spruce_log")
    for x, z in ((2, 2), (8, 2), (2, 8), (8, 8)):
        b.set(x, 2, z, "minecraft:lantern")
    b.set(3, 2, 3, "minecraft:crafting_table")
    b.set(7, 2, 3, "minecraft:smithing_table")
    b.set(5, 2, 5, "minecraft:barrel")
    b.set(3, 2, 7, "minecraft:campfire")
    b.set(7, 2, 7, "originalverse:rune_bricks")
    b.entity("originalverse:npc", ("originalverse_npc", "frontier_guard"), 4, 2, 5)
    b.entity("originalverse:npc", ("originalverse_npc", "rune_scholar"), 7, 2, 5)
    return b


def mycelial_nest():
    b = Blueprint(13, 6, 13)
    for x in range(13):
        for z in range(13):
            dx, dz = x - 6, z - 6
            distance = dx * dx + dz * dz
            if distance <= 34:
                b.set(x, 0, z, "originalverse:fungal_stone")
            if 24 <= distance <= 48:
                b.set(x, 1, z, "minecraft:rooted_dirt")
            if distance in (25, 29, 34, 40, 45):
                b.set(x, 2, z, "originalverse:fungal_growth")
    for x, z, height in ((2, 2, 3), (10, 2, 4), (2, 10, 4), (10, 10, 3), (6, 1, 5), (6, 11, 5)):
        b.fill(x, 1, z, x, height, z, "minecraft:mushroom_stem")
        b.set(x, height + 1 if height + 1 < 6 else height, z, "minecraft:shroomlight")
    b.set(6, 1, 6, "minecraft:glowstone")
    b.set(5, 1, 5, "originalverse:spirit_moss")
    b.set(7, 1, 7, "originalverse:fungal_growth")
    b.entity("originalverse:creature", ("originalverse_creature", "spore_walker"), 4, 1, 6)
    b.entity("originalverse:creature", ("originalverse_creature", "thorn_crawler"), 8, 1, 6)
    b.entity("originalverse:creature", ("originalverse_creature", "rift_hound"), 6, 1, 9)
    return b


def void_arena():
    b = Blueprint(17, 8, 17)
    b.fill(0, 0, 0, 16, 0, 16, "minecraft:polished_blackstone_bricks")
    for x in range(17):
        for z in range(17):
            dx, dz = x - 8, z - 8
            distance = dx * dx + dz * dz
            if 48 <= distance <= 75:
                b.set(x, 1, z, "minecraft:obsidian")
            elif distance <= 4:
                b.set(x, 1, z, "minecraft:crying_obsidian")
            elif distance <= 35 and (x + z) % 4 == 0:
                b.set(x, 1, z, "originalverse:fractured_stone")
    for x, z in ((2, 2), (14, 2), (2, 14), (14, 14)):
        b.fill(x, 1, z, x, 5, z, "minecraft:polished_blackstone")
        b.set(x, 6, z, "minecraft:soul_lantern")
        b.set(x - 1, 1, z, "minecraft:crying_obsidian")
        b.set(x + 1, 1, z, "minecraft:crying_obsidian")
    for step in range(1, 5):
        b.set(8, 1 + step, 1 + step, "minecraft:crying_obsidian")
        b.set(8, 1 + step, 15 - step, "minecraft:crying_obsidian")
    b.set(8, 1, 8, "minecraft:crying_obsidian")
    b.entity("originalverse:creature", ("originalverse_creature", "void_sentinel"), 8, 1, 8)
    return b


def lumen_shrine():
    b = Blueprint(9, 7, 9)
    b.fill(0, 0, 0, 8, 0, 8, "minecraft:quartz_block")
    b.fill(1, 1, 1, 7, 1, 7, "minecraft:smooth_quartz")
    b.fill(2, 2, 2, 6, 2, 6, "minecraft:quartz_bricks")
    for x, z in ((1, 1), (7, 1), (1, 7), (7, 7)):
        b.fill(x, 2, z, x, 5, z, "minecraft:quartz_pillar")
        b.set(x, 6, z, "minecraft:sea_lantern")
    b.fill(3, 3, 0, 5, 4, 0, "minecraft:air")
    b.set(4, 2, 4, "minecraft:beacon")
    b.set(4, 2, 2, "originalverse:resonant_stone")
    b.set(4, 2, 6, "minecraft:glowstone")
    b.set(2, 2, 4, "originalverse:spirit_soil")
    b.set(6, 2, 4, "originalverse:spirit_soil")
    b.entity("originalverse:npc", ("originalverse_npc", "spirit_medic"), 4, 2, 5)
    return b


def generate_worldgen_assets(mod_resources):
    root = Path(mod_resources)
    structures = {
        "frontier_outpost": frontier_outpost(),
        "mycelial_nest": mycelial_nest(),
        "void_arena": void_arena(),
        "lumen_shrine": lumen_shrine()
    }
    structure_biomes = {
        "frontier_outpost": ["minecraft:plains", "minecraft:forest", "minecraft:taiga", "minecraft:savanna"],
        "mycelial_nest": ["minecraft:dark_forest", "minecraft:swamp", "minecraft:mushroom_fields", "minecraft:old_growth_birch_forest"],
        "void_arena": ["minecraft:badlands", "minecraft:eroded_badlands", "minecraft:windswept_hills", "minecraft:old_growth_pine_taiga"],
        "lumen_shrine": ["minecraft:meadow", "minecraft:flower_forest", "minecraft:sunflower_plains", "minecraft:birch_forest"]
    }
    placements = {
        "frontier_outpost": (34, 10, 6213371),
        "mycelial_nest": (38, 12, 6213372),
        "void_arena": (56, 16, 6213373),
        "lumen_shrine": (42, 13, 6213374)
    }
    for identifier, blueprint in structures.items():
        write_structure(root / "data/originalverse/structures" / f"{identifier}.nbt",
                        [blueprint.width, blueprint.height, blueprint.depth],
                        blueprint.blocks, blueprint.entities)
        pool = {
            "fallback": "minecraft:empty",
            "elements": [{
                "weight": 1,
                "element": {
                    "element_type": "minecraft:single_pool_element",
                    "location": f"originalverse:{identifier}",
                    "processors": "minecraft:empty",
                    "projection": "rigid"
                }
            }]
        }
        structure = {
            "type": "minecraft:jigsaw",
            "biomes": structure_biomes[identifier],
            "step": "surface_structures",
            "spawn_overrides": {},
            "terrain_adaptation": "beard_thin",
            "start_pool": f"originalverse:{identifier}/start",
            "size": 1,
            "start_height": {"absolute": 0},
            "project_start_to_heightmap": "WORLD_SURFACE_WG",
            "max_distance_from_center": 80,
            "use_expansion_hack": False
        }
        spacing, separation, salt = placements[identifier]
        structure_set = {
            "structures": [{"structure": f"originalverse:{identifier}", "weight": 1}],
            "placement": {
                "type": "minecraft:random_spread",
                "spacing": spacing,
                "separation": separation,
                "salt": salt
            }
        }
        base = root / "data/originalverse"
        (base / "worldgen/template_pool" / identifier).mkdir(parents=True, exist_ok=True)
        (base / "worldgen/structure").mkdir(parents=True, exist_ok=True)
        (base / "worldgen/structure_set").mkdir(parents=True, exist_ok=True)
        (base / "worldgen/template_pool" / identifier / "start.json").write_text(
            json.dumps(pool, indent=2) + "\n", encoding="utf-8")
        (base / "worldgen/structure" / f"{identifier}.json").write_text(
            json.dumps(structure, indent=2) + "\n", encoding="utf-8")
        (base / "worldgen/structure_set" / f"{identifier}.json").write_text(
            json.dumps(structure_set, indent=2) + "\n", encoding="utf-8")

    modifier = {
        "type": "forge:add_spawns",
        "biomes": "#minecraft:is_overworld",
        "spawners": {"type": "originalverse:creature", "weight": 12, "minCount": 1, "maxCount": 2}
    }
    modifier_path = root / "data/originalverse/forge/biome_modifier/overworld_creatures.json"
    modifier_path.parent.mkdir(parents=True, exist_ok=True)
    modifier_path.write_text(json.dumps(modifier, indent=2) + "\n", encoding="utf-8")
    (root / "data/originalverse/tags/biome").mkdir(parents=True, exist_ok=True)
    (root / "data/originalverse/tags/biome/has_structure.json").write_text(
        json.dumps({"replace": False, "values": []}, indent=2) + "\n", encoding="utf-8")
