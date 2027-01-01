from __future__ import annotations

import json
import sys
from pathlib import Path
import re
from typing import Any

ROOT = Path(__file__).resolve().parents[2]
MOD_ROOT = ROOT / "mods" / "arsenal-anomaly"
RESOURCES = MOD_ROOT / "src" / "main" / "resources"
ASSETS = RESOURCES / "assets"
LANG_DIR = ASSETS / "arsenalanomaly" / "lang"
MODEL_DIR = ASSETS / "arsenalanomaly" / "models" / "item"
PNG_SIGNATURE = bytes.fromhex("89504e470d0a1a0a")


class DuplicateKeyError(ValueError):
    pass


def unique_object(pairs: list[tuple[str, Any]]) -> dict[str, Any]:
    result: dict[str, Any] = {}
    for key, value in pairs:
        if key in result:
            raise DuplicateKeyError(f"duplicate JSON key: {key}")
        result[key] = value
    return result


def read_json(path: Path) -> Any:
    with path.open("r", encoding="utf-8") as handle:
        return json.load(handle, object_pairs_hook=unique_object)


def fail(errors: list[str], message: str) -> None:
    errors.append(message)


def main() -> int:
    errors: list[str] = []
    json_files = sorted(RESOURCES.rglob("*.json")) + sorted(RESOURCES.rglob("*.mcmeta"))

    for path in json_files:
        try:
            read_json(path)
        except (OSError, UnicodeError, json.JSONDecodeError, DuplicateKeyError) as exc:
            fail(errors, f"{path.relative_to(ROOT)}: invalid JSON: {exc}")

    locale_paths = {
        "en_us": LANG_DIR / "en_us.json",
        "pt_br": LANG_DIR / "pt_br.json",
    }
    locales: dict[str, dict[str, Any]] = {}
    for locale, path in locale_paths.items():
        if not path.is_file():
            fail(errors, f"missing required locale file: {path.relative_to(ROOT)}")
            continue
        try:
            value = read_json(path)
            if not isinstance(value, dict):
                fail(errors, f"{path.relative_to(ROOT)}: locale root must be an object")
                continue
            locales[locale] = value
        except (OSError, UnicodeError, json.JSONDecodeError, DuplicateKeyError) as exc:
            fail(errors, f"{path.relative_to(ROOT)}: unable to read locale: {exc}")

    if len(locales) == 2:
        en_keys = set(locales["en_us"])
        pt_keys = set(locales["pt_br"])
        for key in sorted(en_keys - pt_keys):
            fail(errors, f"pt_br.json is missing translation key: {key}")
        for key in sorted(pt_keys - en_keys):
            fail(errors, f"en_us.json is missing translation key: {key}")
        for locale, values in locales.items():
            for key, value in values.items():
                if not isinstance(value, str) or not value.strip():
                    fail(errors, f"{locale}.json has an empty or non-string translation: {key}")

    model_files = sorted(MODEL_DIR.glob("*.json")) if MODEL_DIR.is_dir() else []
    if not model_files:
        fail(errors, "no item model JSON files were found")

    texture_refs = 0
    for model_path in model_files:
        try:
            model = read_json(model_path)
        except (OSError, UnicodeError, json.JSONDecodeError, DuplicateKeyError):
            continue
        if not isinstance(model, dict):
            fail(errors, f"{model_path.relative_to(ROOT)}: model root must be an object")
            continue
        textures = model.get("textures", {})
        if not isinstance(textures, dict):
            fail(errors, f"{model_path.relative_to(ROOT)}: textures must be an object")
            continue
        for texture_name, reference in textures.items():
            if not isinstance(reference, str) or not reference:
                fail(errors, f"{model_path.relative_to(ROOT)}: invalid texture reference for {texture_name}")
                continue
            if reference.startswith("#"):
                continue
            namespace, separator, texture_path = reference.partition(":")
            if not separator:
                namespace, texture_path = "arsenalanomaly", reference
            if (namespace in {".", ".."}
                    or not re.fullmatch(r"[a-z0-9_.-]+", namespace)
                    or not re.fullmatch(r"[a-z0-9/._-]+", texture_path)
                    or ".." in Path(texture_path).parts):
                fail(errors, f"{model_path.relative_to(ROOT)}: unsafe texture reference: {reference}")
                continue
            if namespace == "minecraft":
                continue
            if namespace != "arsenalanomaly":
                fail(errors, f"{model_path.relative_to(ROOT)}: unsupported external texture namespace: {namespace}")
                continue
            texture_file = ASSETS / namespace / "textures" / f"{texture_path}.png"
            texture_refs += 1
            if not texture_file.is_file():
                fail(errors, f"{model_path.relative_to(ROOT)}: missing texture {reference}")
                continue
            try:
                with texture_file.open("rb") as handle:
                    signature = handle.read(8)
                if signature != PNG_SIGNATURE:
                    fail(errors, f"{texture_file.relative_to(ROOT)}: file is not a valid PNG")
            except OSError as exc:
                fail(errors, f"{texture_file.relative_to(ROOT)}: unable to read texture: {exc}")

    png_files = sorted(ASSETS.rglob("*.png"))
    for texture_file in png_files:
        try:
            with texture_file.open("rb") as handle:
                if handle.read(8) != PNG_SIGNATURE:
                    fail(errors, f"{texture_file.relative_to(ROOT)}: file is not a valid PNG")
        except OSError as exc:
            fail(errors, f"{texture_file.relative_to(ROOT)}: unable to read PNG: {exc}")

    if errors:
        print(f"Arsenal Anomaly asset validation failed with {len(errors)} error(s).", file=sys.stderr)
        for error in errors:
            print(f"ERROR: {error}", file=sys.stderr)
        return 1

    print(
        "Arsenal Anomaly asset validation passed: "
        f"{len(json_files)} JSON/metadata files, "
        f"{len(model_files)} item models, "
        f"{texture_refs} model texture references, "
        f"{len(png_files)} PNG files, "
        f"{len(locales.get('en_us', {}))} matched translation keys."
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
