import argparse
import re
from pathlib import Path


REQUIRED_FILES = {
    "Assets/Scripts/Runtime/Bootstrap/GameBootstrap.cs": "GameBootstrap",
    "Assets/Scripts/Runtime/Player/MobileInputReader.cs": "MobileInputReader",
    "Assets/Scripts/Runtime/Player/MobilePlayerController.cs": "MobilePlayerController",
    "Assets/Scripts/Runtime/Player/CameraFollow.cs": "CameraFollow",
    "Assets/Scripts/Runtime/Combat/CombatController.cs": "CombatController",
    "Assets/Scripts/Runtime/Combat/CombatHealth.cs": "CombatHealth",
    "Assets/Scripts/Runtime/Combat/KiEnergy.cs": "KiEnergy",
    "Assets/Scripts/Runtime/Combat/KiProjectile.cs": "KiProjectile",
    "Assets/Scripts/Runtime/Combat/EnemyBrain.cs": "EnemyBrain",
    "Assets/Scripts/Runtime/Gameplay/PlayerProgression.cs": "PlayerProgression",
    "Assets/Scripts/Runtime/Gameplay/MissionDirector.cs": "MissionDirector",
    "Assets/Scripts/Runtime/Gameplay/PlayerSaveController.cs": "PlayerSaveController",
    "Assets/Scripts/Runtime/Gameplay/PlayerRespawnController.cs": "PlayerRespawnController",
    "Assets/Scripts/Runtime/Gameplay/CombatHud.cs": "CombatHud",
    "Assets/Scripts/Runtime/Timeline/TimelineEngine.cs": "TimelineEngine",
    "Assets/Scripts/Runtime/Timeline/TimelineSaveService.cs": "TimelineSaveService",
    "Assets/Editor/FracturedFighterAssetPostprocessor.cs": "FracturedFighterAssetPostprocessor",
}


def mask_non_code(source):
    output = list(source)
    state = "code"
    index = 0

    while index < len(source):
        char = source[index]
        next_char = source[index + 1] if index + 1 < len(source) else ""

        if state == "code":
            if char == "/" and next_char == "/":
                output[index] = output[index + 1] = " "
                index += 2
                state = "line"
                continue
            if char == "/" and next_char == "*":
                output[index] = output[index + 1] = " "
                index += 2
                state = "block"
                continue
            if char == '"':
                output[index] = " "
                state = "string"
            elif char == "'":
                output[index] = " "
                state = "char"
        elif state == "line":
            if char == "\n":
                state = "code"
            else:
                output[index] = " "
        elif state == "block":
            output[index] = " "
            if char == "*" and next_char == "/":
                output[index + 1] = " "
                index += 1
                state = "code"
        elif state in ("string", "char"):
            output[index] = " " if char != "\n" else "\n"
            terminator = '"' if state == "string" else "'"
            if char == "\\":
                if index + 1 < len(source):
                    output[index + 1] = " "
                    index += 1
            elif char == terminator:
                state = "code"

        index += 1

    return "".join(output)


def validate_csharp_balance(path):
    source = path.read_text(encoding="utf-8")
    code = mask_non_code(source)
    pairs = {")": "(", "]": "[", "}": "{"}
    stack = []

    for line_number, line in enumerate(code.splitlines(), start=1):
        for char in line:
            if char in "([{":
                stack.append((char, line_number))
            elif char in pairs:
                if not stack or stack[-1][0] != pairs[char]:
                    return f"{path}: unmatched {char} on line {line_number}"
                stack.pop()

    if stack:
        opener, line_number = stack[-1]
        return f"{path}: unclosed {opener} from line {line_number}"
    return None


def validate_project(project_root):
    errors = []
    sources = {}

    for relative_path, class_name in REQUIRED_FILES.items():
        path = project_root / relative_path
        if not path.is_file():
            errors.append(f"Missing source file: {relative_path}")
            continue

        source = path.read_text(encoding="utf-8")
        sources[class_name] = source
        if not re.search(r"\bclass\s+" + re.escape(class_name) + r"\b", source):
            errors.append(f"Class declaration missing: {class_name} ({relative_path})")

    for path in sorted(project_root.rglob("*.cs")):
        issue = validate_csharp_balance(path)
        if issue:
            errors.append(issue)

    required_contracts = {
        "GameBootstrap": ["CreateEnemy(", "MissionDirector", "PlayerSaveController", "PlayerRespawnController", "Resources.Load<GameObject>(\"FracturedFighter\")", "Instantiate(fighterPrefab"],
        "FracturedFighterAssetPostprocessor": ["OnPostprocessAllAssets", "FracturedFighter.glb", "Resources/FracturedFighter.prefab", "SaveAsPrefabAsset"],
        "CombatController": ["Physics.OverlapSphere", "target.ApplyDamage", "kiEnergy.TrySpend"],
        "KiProjectile": ["OnTriggerEnter", "target.ApplyDamage"],
        "EnemyBrain": ["targetHealth.ApplyDamage", "CharacterController"],
        "MissionDirector": [
            "TimelineSaveService.TryLoad",
            "TimelineSaveService.Save",
            "MissionCompleted?.Invoke",
            "timeline.Fork",
            "PlayerPrefs.SetString",
            "protect-survivors",
            "pursue-raiders",
            "GUI.Button",
        ],
        "PlayerSaveController": ["File.Copy", ".bak", "OnApplicationPause", "TryRestoreBackup"],
        "PlayerRespawnController": ["health.Died", "health.Restore", "respawnAt"],
        "MobileInputReader": ["LookDelta", "IsLookZone"],
        "CameraFollow": ["AddLook", "Quaternion.Euler"],
    }

    for class_name, tokens in required_contracts.items():
        source = sources.get(class_name, "")
        for token in tokens:
            if token not in source:
                errors.append(f"Gameplay contract missing: {class_name} -> {token}")

    combat = sources.get("CombatController", "")
    if "Prototype strike input received" in combat:
        errors.append("CombatController still contains the old input-only attack placeholder.")

    return errors


def main():
    parser = argparse.ArgumentParser()
    default_root = Path(__file__).resolve().parents[2] / "Game"
    parser.add_argument("--project", type=Path, default=default_root)
    args = parser.parse_args()

    errors = validate_project(args.project)
    if errors:
        print("GAMEPLAY VALIDATION FAILED")
        for error in errors:
            print(" - " + error)
        raise SystemExit(1)

    file_count = sum(1 for _ in args.project.rglob("*.cs"))
    print(f"GAMEPLAY VALIDATION PASSED: {len(REQUIRED_FILES)} required components; {file_count} C# files; delimiters and runtime contracts valid.")


if __name__ == "__main__":
    main()
