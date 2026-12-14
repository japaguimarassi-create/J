import json
from pathlib import Path

CREATURE_TYPES = ("cinerary", "crystal", "fungal", "aquatic", "metallic", "spiritual",
                  "dimensional", "verdant", "aerial", "radiant", "draconic", "resonance")
NPC_ROLES = ("trader", "healer", "mentor", "quest", "guide", "trial")


def cube(origin, size, uv, inflate=0):
    result = {"origin": origin, "size": size, "uv": uv}
    if inflate:
        result["inflate"] = inflate
    return result


def bone(name, pivot, cubes=None, parent="root"):
    result = {"name": name, "pivot": pivot}
    if parent:
        result["parent"] = parent
    if cubes:
        result["cubes"] = cubes
    return result


def base_rig():
    return [
        bone("root", [0, 0, 0], parent=None),
        bone("body", [0, 12, 0], [cube([-4, 12, -2], [8, 12, 4], [16, 16])]),
        bone("head", [0, 24, 0], [cube([-4, 24, -4], [8, 8, 8], [0, 0]),
                                     cube([-4, 24, -4], [8, 8, 8], [32, 0], .25)]),
        bone("left_arm", [5, 22, 0], [cube([4, 10, -2], [4, 12, 4], [32, 48])]),
        bone("right_arm", [-5, 22, 0], [cube([-8, 10, -2], [4, 12, 4], [40, 16])]),
        bone("left_leg", [2, 12, 0], [cube([0, 0, -2], [4, 12, 4], [0, 16])]),
        bone("right_leg", [-2, 12, 0], [cube([-4, 0, -2], [4, 12, 4], [16, 48])]),
        bone("tail", [0, 13, 2], parent="body"),
        bone("left_wing", [3, 19, 1]),
        bone("right_wing", [-3, 19, 1]),
        bone("crest", [0, 29, 0], parent="head"),
        bone("jaw", [0, 25, -3], parent="head")
    ]


def creature_rig(family):
    bones = base_rig()
    parts = {entry["name"]: entry for entry in bones}
    head, body, tail = parts["head"], parts["body"], parts["tail"]
    crest, left_wing, right_wing = parts["crest"], parts["left_wing"], parts["right_wing"]
    if family == "cinerary":
        head["cubes"] += [cube([-3, 31, -3], [2, 4, 2], [24, 0]), cube([1, 31, -3], [2, 4, 2], [54, 0])]
        body["cubes"].append(cube([-4.5, 16, -2.5], [9, 5, 5], [32, 20], .3))
        tail["cubes"] = [cube([-1.5, 2, 1], [3, 11, 3], [48, 8])]
    elif family == "crystal":
        crest["cubes"] = [cube([-3, 0, -2], [2, 6, 3], [48, 0]), cube([-1, 1, -3], [3, 8, 3], [52, 0]), cube([2, 0, -2], [2, 5, 3], [24, 0])]
        body["cubes"].append(cube([-4, 16, 2], [8, 5, 3], [40, 12]))
    elif family == "fungal":
        head["cubes"].append(cube([-6, 29, -6], [12, 3, 12], [16, 32], .15))
        crest["cubes"] = [cube([-2, 0, -2], [4, 5, 4], [48, 20])]
        body["cubes"].append(cube([-5, 14, 2], [10, 5, 3], [32, 28]))
    elif family == "aquatic":
        body["cubes"] = [cube([-5, 11, -3], [10, 12, 6], [16, 16])]
        tail["cubes"] = [cube([-2, -2, 1], [4, 10, 4], [48, 8])]
        left_wing["cubes"] = [cube([0, -1, 0], [6, 8, 1], [40, 32])]
        right_wing["cubes"] = [cube([-6, -1, 0], [6, 8, 1], [40, 32])]
    elif family == "metallic":
        body["cubes"].append(cube([-5, 17, -3], [10, 6, 6], [32, 16], .4))
        parts["left_arm"]["cubes"].append(cube([3, 18, -3], [6, 4, 6], [40, 40], .3))
        parts["right_arm"]["cubes"].append(cube([-9, 18, -3], [6, 4, 6], [40, 40], .3))
        head["cubes"].append(cube([-4.5, 24, -4.5], [9, 3, 9], [28, 16], .2))
    elif family == "spiritual":
        body["cubes"] = [cube([-3, 12, -2], [6, 11, 4], [16, 16])]
        crest["cubes"] = [cube([-2, 0, -2], [4, 5, 4], [48, 8])]
        bones += [bone("spirit_orb_left", [7, 18, 0], [cube([-1, -1, -1], [2, 2, 2], [56, 0])]),
                  bone("spirit_orb_right", [-7, 18, 0], [cube([-1, -1, -1], [2, 2, 2], [48, 8])])]
    elif family == "dimensional":
        crest["cubes"] = [cube([-3, 0, -2], [2, 7, 2], [48, 0]), cube([1, 1, -2], [2, 6, 2], [52, 0])]
        tail["cubes"] = [cube([-1, 0, 1], [2, 8, 2], [48, 28])]
        bones += [bone("rift_shard_left", [7, 17, 0], [cube([-1, -4, -1], [2, 8, 2], [56, 16])]),
                  bone("rift_shard_right", [-7, 17, 0], [cube([-1, -4, -1], [2, 8, 2], [56, 26])])]
    elif family == "verdant":
        crest["cubes"] = [cube([-5, 0, -2], [2, 9, 2], [48, 0]), cube([3, 0, -2], [2, 9, 2], [52, 0])]
        tail["cubes"] = [cube([-1, 1, 1], [2, 9, 2], [48, 12])]
        body["cubes"].append(cube([-4.5, 15, 2], [9, 6, 2], [40, 24]))
    elif family in ("aerial", "radiant"):
        wing_size = 11 if family == "aerial" else 9
        left_wing["cubes"] = [cube([0, -2, 0], [wing_size, 12 if family == "aerial" else 11, 1], [32, 32])]
        right_wing["cubes"] = [cube([-wing_size, -2, 0], [wing_size, 12 if family == "aerial" else 11, 1], [40, 32])]
        if family == "radiant":
            crest["cubes"] = [cube([-5, 0, -1], [10, 2, 2], [40, 16])]
            body["cubes"].append(cube([-4.5, 15, -2.5], [9, 8, 5], [32, 24], .2))
        else:
            tail["cubes"] = [cube([-1, 0, 1], [2, 8, 2], [48, 12])]
            head["cubes"].append(cube([-5, 27, -3], [10, 2, 2], [28, 24]))
    elif family == "draconic":
        head["cubes"] += [cube([-4, 30, -3], [2, 5, 2], [48, 0]), cube([2, 30, -3], [2, 5, 2], [52, 0])]
        tail["cubes"] = [cube([-2, -3, 1], [4, 12, 4], [48, 8])]
        left_wing["cubes"] = [cube([0, -2, 0], [10, 10, 1], [32, 32])]
        right_wing["cubes"] = [cube([-10, -2, 0], [10, 10, 1], [42, 32])]
    elif family == "resonance":
        head["cubes"].append(cube([-5, 26, -4], [10, 3, 8], [28, 24]))
        crest["cubes"] = [cube([-1, 0, -1], [2, 8, 2], [48, 0])]
        bones += [bone("resonance_disc_left", [7, 19, 0], [cube([-2, -2, -1], [4, 4, 2], [52, 0])]),
                  bone("resonance_disc_right", [-7, 19, 0], [cube([-2, -2, -1], [4, 4, 2], [48, 8])])]
    return bones


def npc_rig(role):
    bones = base_rig()
    parts = {entry["name"]: entry for entry in bones}
    if role == "trader":
        bones.append(bone("backpack", [0, 17, 3], [cube([-3, -3, 0], [6, 7, 3], [40, 16])]))
        parts["body"]["cubes"].append(cube([-4.5, 12, -2.5], [9, 7, 5], [32, 24], .2))
    elif role == "healer":
        parts["body"]["cubes"].append(cube([-4.5, 6, -2.5], [9, 13, 5], [32, 16], .15))
        parts["crest"]["cubes"] = [cube([-5, 0, -5], [10, 2, 10], [24, 0])]
    elif role == "mentor":
        parts["left_arm"]["cubes"].append(cube([3, 12, -2.5], [5, 4, 5], [40, 40], .15))
        parts["right_arm"]["cubes"].append(cube([-8, 12, -2.5], [5, 4, 5], [40, 44], .15))
        parts["body"]["cubes"].append(cube([-4.5, 18, -2.5], [9, 5, 5], [32, 24], .15))
    elif role == "quest":
        parts["body"]["cubes"].append(cube([-5, 17, -2.5], [10, 5, 5], [28, 24], .2))
        bones.append(bone("belt_pack", [0, 13, 2], [cube([-2, -2, 0], [4, 4, 2], [48, 16])]))
    elif role == "guide":
        parts["crest"]["cubes"] = [cube([-5, 0, -5], [10, 3, 10], [24, 0])]
        bones.append(bone("satchel", [5, 16, 1], [cube([-1, -2, -1], [3, 5, 3], [48, 24])]))
    elif role == "trial":
        parts["head"]["cubes"] += [cube([-5, 27, -3], [2, 5, 2], [48, 0]), cube([3, 27, -3], [2, 5, 2], [52, 0])]
        parts["body"]["cubes"].append(cube([-5, 16, -2.5], [10, 7, 5], [32, 32], .25))
    return bones


def geo_doc(identifier, bones):
    return {"format_version": "1.12.0", "minecraft:geometry": [{
        "description": {"identifier": identifier, "texture_width": 64, "texture_height": 64,
                        "visible_bounds_width": 3.5, "visible_bounds_height": 3.8,
                        "visible_bounds_offset": [0, 1.1, 0]},
        "bones": bones
    }]}


def animations(prefix):
    return {"format_version": "1.8.0", "animations": {
        f"animation.originalverse.{prefix}.idle": {
            "loop": True, "animation_length": 2.0,
            "bones": {"body": {"rotation": {"0.0": [0, 0, -1], "1.0": [0, 0, 1], "2.0": [0, 0, -1]}},
                      "head": {"rotation": {"0.0": [0, 0, 0], "1.0": [1.5, 0, 0], "2.0": [0, 0, 0]}}}},
        f"animation.originalverse.{prefix}.walk": {
            "loop": True, "animation_length": 1.0,
            "bones": {"left_leg": {"rotation": {"0.0": [24, 0, 0], "0.5": [-24, 0, 0], "1.0": [24, 0, 0]}},
                      "right_leg": {"rotation": {"0.0": [-24, 0, 0], "0.5": [24, 0, 0], "1.0": [-24, 0, 0]}},
                      "left_arm": {"rotation": {"0.0": [-18, 0, 0], "0.5": [18, 0, 0], "1.0": [-18, 0, 0]}},
                      "right_arm": {"rotation": {"0.0": [18, 0, 0], "0.5": [-18, 0, 0], "1.0": [18, 0, 0]}},
                      "body": {"position": {"0.0": [0, 0, 0], "0.5": [0, 0.35, 0], "1.0": [0, 0, 0]}}}},
        f"animation.originalverse.{prefix}.attack": {
            "animation_length": .55,
            "bones": {"right_arm": {"rotation": {"0.0": [0, 0, 0], "0.18": [-95, 0, -15], "0.38": [32, 0, 18], "0.55": [0, 0, 0]}},
                      "body": {"rotation": {"0.0": [0, 0, 0], "0.18": [0, -8, 0], "0.38": [0, 8, 0], "0.55": [0, 0, 0]}}}},
        f"animation.originalverse.{prefix}.hurt": {
            "animation_length": .35,
            "bones": {"body": {"rotation": {"0.0": [0, 0, 0], "0.12": [0, 0, 10], "0.35": [0, 0, 0]}}}},
        f"animation.originalverse.{prefix}.special": {
            "animation_length": 1.2,
            "bones": {
                "body": {"rotation": {"0.0": [0, 0, 0], "0.25": [-8, 0, -4], "0.6": [4, 0, 3], "1.2": [0, 0, 0]},
                         "position": {"0.0": [0, 0, 0], "0.35": [0, 1.2, 0], "1.2": [0, 0, 0]}},
                "head": {"rotation": {"0.0": [0, 0, 0], "0.3": [-16, 0, 0], "0.65": [8, 0, 0], "1.2": [0, 0, 0]}},
                "left_arm": {"rotation": {"0.0": [0, 0, 0], "0.3": [-35, 0, 30], "0.65": [18, 0, -12], "1.2": [0, 0, 0]}},
                "right_arm": {"rotation": {"0.0": [0, 0, 0], "0.3": [-35, 0, -30], "0.65": [18, 0, 12], "1.2": [0, 0, 0]}},
                "left_wing": {"rotation": {"0.0": [0, 0, 0], "0.35": [0, 0, 65], "1.2": [0, 0, 0]}},
                "right_wing": {"rotation": {"0.0": [0, 0, 0], "0.35": [0, 0, -65], "1.2": [0, 0, 0]}},
                "crest": {"rotation": {"0.0": [0, 0, 0], "0.35": [-18, 0, 0], "1.2": [0, 0, 0]}}
            }},
        f"animation.originalverse.{prefix}.wave": {
            "animation_length": .8,
            "bones": {"right_arm": {"rotation": {"0.0": [0, 0, 0], "0.2": [0, 0, -105], "0.55": [0, 0, -80], "0.8": [0, 0, 0]}}}}
    }}


def validate_uv_bounds(document, source):
    for geometry in document.get("minecraft:geometry", []):
        width = geometry.get("description", {}).get("texture_width", 64)
        height = geometry.get("description", {}).get("texture_height", 64)
        for part in geometry.get("bones", []):
            for cube_data in part.get("cubes", []):
                uv = cube_data.get("uv")
                if not isinstance(uv, list) or len(uv) != 2:
                    continue
                size = cube_data.get("size", [0, 0, 0])
                end_u = float(uv[0]) + 2 * (float(size[0]) + float(size[2]))
                end_v = float(uv[1]) + float(size[1]) + float(size[2])
                if end_u > width or end_v > height:
                    raise ValueError(
                        f"UV overflow in {source}: bone={part.get('name')} "
                        f"uv={uv} cube_size={size} extent=({end_u}, {end_v}) atlas=({width}, {height})"
                    )


def write_json(path, value):
    if "minecraft:geometry" in value:
        validate_uv_bounds(value, path)
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, indent=2) + "\n", encoding="utf-8")


def scale_rig(bones, factors):
    sx, sy, sz = factors
    for entry in bones:
        entry["pivot"] = [round(entry["pivot"][0] * sx, 4),
                          round(entry["pivot"][1] * sy, 4),
                          round(entry["pivot"][2] * sz, 4)]
        for part in entry.get("cubes", []):
            origin = part["origin"]
            size = part["size"]
            part["origin"] = [round(origin[0] * sx, 4),
                              round(origin[1] * sy, 4),
                              round(origin[2] * sz, 4)]
            part["size"] = [round(size[0] * sx, 4),
                            round(size[1] * sy, 4),
                            round(size[2] * sz, 4)]
            if "inflate" in part:
                part["inflate"] = round(part["inflate"] * (sx + sy + sz) / 3, 4)
    return bones


def creature_scale(size):
    if size == "small":
        return (1.1, 0.425, 1.1)
    if size == "large":
        return (2.5, 1.175, 2.5)
    if size == "boss":
        return (3.5, 1.65, 3.5)
    return (1.6, 0.9, 1.6)


def add_archetype_signature(bones, identifier, category):
    seed = sum((index + 1) * ord(char) for index, char in enumerate(identifier))
    count = 1 + seed % 3
    for index in range(count):
        side = -1 if (seed >> (index + 1)) & 1 else 1
        offset = ((seed >> (index * 3)) % 3) - 1
        height = 17 + ((seed >> (index * 2)) % 5)
        if category == "creature":
            if index % 3 == 0:
                name = f"signature_spine_{index}"
                pivot = [side * (3 + index), height, 1]
                part = cube([side * (3 + index) - 1, height, 0], [2, 4 + offset, 2],
                            [56, 32 + index * 8], 0.12)
            elif index % 3 == 1:
                name = f"signature_horn_{index}"
                pivot = [side * 2, 27 + offset, -2]
                part = cube([side * 2 - 1, 27 + offset, -3], [2, 4, 2],
                            [48 + index * 4, 48], 0.08)
            else:
                name = f"signature_carapace_{index}"
                pivot = [side * 4, 19 + offset, 0]
                part = cube([side * 3 - 1, 18 + offset, -3], [3, 4, 6],
                            [32 + index * 4, 48], 0.15)
            bones.append(bone(name, pivot, [part], parent="root"))
        else:
            if index % 3 == 0:
                name = f"npc_badge_{index}"
                pivot = [side * 2, 18 + offset, -3]
                part = cube([side * 2 - 1, 18 + offset, -3.5], [2, 3, 1],
                            [50, 48 + index * 4], 0.05)
            elif index % 3 == 1:
                name = f"npc_shoulder_{index}"
                pivot = [side * 4, 21, 0]
                part = cube([side * 4 - 2, 19 + offset, -2], [4, 3, 4],
                            [40 + index * 2, 48], 0.12)
            else:
                name = f"npc_accessory_{index}"
                pivot = [side * 5, 15 + offset, 1]
                part = cube([side * 5 - 1, 14 + offset, 0], [2, 5, 3],
                            [44 + index * 2, 40 + index * 4], 0.08)
            bones.append(bone(name, pivot, [part], parent="root"))
    return bones


def generate_gecko_assets(pack_dir, mod_dir, creature_catalog, npc_catalog):
    for root in (Path(pack_dir) / "assets/originalverse", Path(mod_dir) / "assets/originalverse"):
        models = root / "geo/entity"
        anims = root / "animations/entity"
        creature_root = models / "creature"
        npc_root = models / "npc"

        for family in CREATURE_TYPES:
            write_json(creature_root / "families" / f"{family}.geo.json",
                       geo_doc(f"geometry.originalverse.creature.family.{family}", creature_rig(family)))
        for role in NPC_ROLES:
            write_json(npc_root / "roles" / f"{role}.geo.json",
                       geo_doc(f"geometry.originalverse.npc.role.{role}", npc_rig(role)))

        for definition in creature_catalog:
            identifier = definition["id"]
            family = definition["type"]
            bones = creature_rig(family)
            bones = add_archetype_signature(bones, identifier, "creature")
            write_json(creature_root / f"{identifier}.geo.json",
                       geo_doc(f"geometry.originalverse.creature.{identifier}", bones))

        for definition in npc_catalog:
            identifier = definition["id"]
            role = definition["role"]
            bones = npc_rig(role)
            bones = add_archetype_signature(bones, identifier, "npc")
            write_json(npc_root / f"{identifier}.geo.json",
                       geo_doc(f"geometry.originalverse.npc.{identifier}", bones))

        write_json(anims / "creature.animation.json", animations("creature"))
        write_json(anims / "npc.animation.json", animations("npc"))
