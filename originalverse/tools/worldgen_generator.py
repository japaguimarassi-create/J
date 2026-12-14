import argparse
import gzip
import json
import struct
from pathlib import Path

DATA_VERSION = 3465


def named(tag_type, name, payload):
    encoded = name.encode("utf-8")
    return bytes([tag_type]) + struct.pack(">H", len(encoded)) + encoded + payload


def tag_int(value):
    return struct.pack(">i", int(value))


def tag_string(value):
    encoded = value.encode("utf-8")
    return struct.pack(">H", len(encoded)) + encoded


def compound(entries):
    return b"".join(entries) + b"\x00"


def list_tag(element_type, values):
    return bytes([element_type]) + struct.pack(">i", len(values)) + b"".join(values)


def int_array(values):
    return struct.pack(">i", len(values)) + b"".join(tag_int(value) for value in values)


def encode_structure(size, blocks):
    palette_names = sorted({block for _, block in blocks})
    palette_index = {name: index for index, name in enumerate(palette_names)}
    palette = []
    for name in palette_names:
        palette.append(compound([named(8, "Name", tag_string(name))]))
    block_entries = []
    for (x, y, z), name in blocks:
        block_entries.append(compound([
            named(11, "pos", int_array([x, y, z])),
            named(3, "state", tag_int(palette_index[name]))
        ]))
    root = compound([
        named(3, "DataVersion", tag_int(DATA_VERSION)),
        named(9, "size", list_tag(3, [tag_int(value) for value in size])),
        named(9, "palette", list_tag(10, palette)),
        named(9, "blocks", list_tag(10, block_entries)),
        named(9, "entities", list_tag(10, []))
    ])
    return gzip.compress(named(10, "", root), mtime=0)


def grid(width, height, depth, default="minecraft:air"):
    return {(x, y, z): default for x in range(width) for y in range(height) for z in range(depth)}


def build_outpost():
    blocks = grid(11, 7, 11)
    def put(x, y, z, block):
        blocks[(x, y, z)] = "minecraft:" + block
    for x in range(11):
        for z in range(11):
            put(x, 0, z, "spruce_planks" if (x + z) % 4 else "stone_bricks")
    for x in range(11):
        for y in range(1, 5):
            put(x, y, 0, "stone_bricks")
            put(x, y, 10, "stone_bricks")
    for z in range(1, 10):
        for y in range(1, 5):
            put(0, y, z, "stone_bricks")
            put(10, y, z, "stone_bricks")
    for x, z in ((0,0),(10,0),(0,10),(10,10)):
        for y in range(1, 6):
            put(x, y, z, "stripped_spruce_log")
    for x in range(11):
        for z in range(11):
            put(x, 5, z, "spruce_planks")
    for x, z in ((2,2),(8,2),(2,8),(8,8)):
        put(x, 2, z, "lantern")
    put(2,1,7,"crafting_table")
    put(8,1,7,"barrel")
    put(5,1,5,"smithing_table")
    for x in range(4,7):
        put(x, 6, 5, "spruce_slab")
    return [11,7,11], blocks


def build_nest():
    blocks = grid(13, 6, 13)
    def put(x, y, z, block):
        blocks[(x, y, z)] = "minecraft:" + block
    for x in range(13):
        for z in range(13):
            dx, dz = x-6, z-6
            if dx*dx + dz*dz <= 34:
                put(x,0,z,"deepslate_tiles")
            if 24 <= dx*dx + dz*dz <= 42:
                put(x,1,z,"cobbled_deepslate")
                if (x+z)%3 == 0:
                    put(x,2,z,"basalt")
    for x,z in ((2,2),(10,2),(2,10),(10,10)):
        put(x,1,z,"shroomlight")
        put(x,2,z,"mushroom_stem")
        put(x,3,z,"red_mushroom_block")
    put(6,1,6,"magma_block")
    put(6,2,6,"soul_fire")
    for x,z in ((4,6),(8,6),(6,4),(6,8)):
        put(x,1,z,"moss_block")
        put(x,2,z,"glow_lichen")
    return [13,6,13], blocks


def build_arena():
    blocks = grid(17, 8, 17)
    def put(x, y, z, block):
        blocks[(x, y, z)] = "minecraft:" + block
    for x in range(17):
        for z in range(17):
            put(x,0,z,"polished_blackstone_bricks")
            dx,dz=x-8,z-8
            if 45 <= dx*dx+dz*dz <= 68:
                put(x,1,z,"obsidian")
    for x,z in ((1,1),(15,1),(1,15),(15,15)):
        for y in range(1,7):
            put(x,y,z,"polished_blackstone")
        put(x,7,z,"soul_lantern")
    for x,z in ((4,4),(12,4),(4,12),(12,12)):
        put(x,1,z,"crying_obsidian")
    put(8,1,8,"crying_obsidian")
    return [17,8,17], blocks


def build_shrine():
    blocks = grid(9, 8, 9)
    def put(x, y, z, block):
        blocks[(x, y, z)] = "minecraft:" + block
    for x in range(9):
        for z in range(9):
            put(x,0,z,"quartz_block")
            if 1 <= x <= 7 and 1 <= z <= 7:
                put(x,1,z,"smooth_quartz")
    for x,z in ((1,1),(7,1),(1,7),(7,7)):
        for y in range(2,6):
            put(x,y,z,"quartz_pillar")
        put(x,6,z,"sea_lantern")
    put(4,2,4,"gold_block")
    put(4,3,4,"sea_lantern")
    for x,z in ((4,1),(4,7),(1,4),(7,4)):
        put(x,2,z,"glowstone")
    return [9,8,9], blocks


STRUCTURES = {
    "frontier_outpost": {
        "builder": build_outpost,
        "biomes": ["minecraft:plains", "minecraft:taiga", "minecraft:meadow", "minecraft:savanna", "minecraft:forest", "minecraft:birch_forest"],
        "spacing": 42, "separation": 12, "salt": 78124011
    },
    "mycelial_nest": {
        "builder": build_nest,
        "biomes": ["minecraft:dark_forest", "minecraft:mushroom_fields", "minecraft:old_growth_birch_forest"],
        "spacing": 38, "separation": 10, "salt": 78124012
    },
    "void_arena": {
        "builder": build_arena,
        "biomes": ["minecraft:end_highlands", "minecraft:end_midlands", "minecraft:small_end_islands"],
        "spacing": 54, "separation": 18, "salt": 78124013
    },
    "lumen_shrine": {
        "builder": build_shrine,
        "biomes": ["minecraft:meadow", "minecraft:sunflower_plains", "minecraft:flower_forest", "minecraft:plains"],
        "spacing": 46, "separation": 14, "salt": 78124014
    }
}


def write_json(path, payload):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(payload, indent=2) + "\n", encoding="utf-8")


def generate(output):
    base = output / "data" / "originalverse"
    generated = []
    for identifier, definition in STRUCTURES.items():
        size, blocks = definition["builder"]()
        template_path = base / "structures" / (identifier + ".nbt")
        template_path.parent.mkdir(parents=True, exist_ok=True)
        template_path.write_bytes(encode_structure(size, list(blocks.items())))
        pool_id = "originalverse:" + identifier
        write_json(base / "worldgen" / "template_pool" / (identifier + ".json"), {
            "fallback": "minecraft:empty",
            "elements": [{
                "weight": 1,
                "element": {
                    "element_type": "minecraft:single_pool_element",
                    "location": pool_id,
                    "processors": "minecraft:empty",
                    "projection": "rigid"
                }
            }]
        })
        write_json(base / "worldgen" / "structure" / (identifier + ".json"), {
            "type": "minecraft:jigsaw",
            "biomes": definition["biomes"],
            "step": "surface_structures",
            "spawn_overrides": {},
            "terrain_adaptation": "beard_thin",
            "start_pool": pool_id,
            "size": 0,
            "start_height": {"absolute": 0},
            "project_start_to_heightmap": "WORLD_SURFACE_WG",
            "max_distance_from_center": 80,
            "use_expansion_hack": False
        })
        write_json(base / "worldgen" / "structure_set" / (identifier + ".json"), {
            "structures": [{"structure": "originalverse:" + identifier, "weight": 1}],
            "placement": {
                "type": "minecraft:random_spread",
                "spacing": definition["spacing"],
                "separation": definition["separation"],
                "salt": definition["salt"]
            }
        })
        generated.append({"id": identifier, "size": size, "blocks": len(blocks),
                          "biomes": definition["biomes"], "template": str(template_path)})
    return generated


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    for item in generate(args.output):
        print(f"{item['id']}: {item['size']} | {item['blocks']} blocks | {len(item['biomes'])} biomes")
