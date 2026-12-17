from flyer.training.multilingual import SUPPORTED_LANGUAGE_CODES, validate_multilingual_manifest


def test_language_registry_exceeds_fifty_five_languages():
    assert len(SUPPORTED_LANGUAGE_CODES) >= 55


def test_multilingual_manifest_requires_minimum_examples():
    languages = sorted(SUPPORTED_LANGUAGE_CODES)[:55]
    manifest = {"languages": {code: 1500 for code in languages}}
    result = validate_multilingual_manifest(manifest)
    assert result["valid"] is True
    assert result["language_count"] == 55


def test_multilingual_manifest_rejects_insufficient_coverage():
    result = validate_multilingual_manifest({"languages": {"en": 2000, "pt": 50}})
    assert result["valid"] is False
