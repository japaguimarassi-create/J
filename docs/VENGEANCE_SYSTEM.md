# Vengeful Curse Resolution

The vengeance system uses explicit entity identity, not display names, guessed class names, or random replacement selection.

## Resolution order

1. Entity profiles are loaded from datapacks under `data/<namespace>/entity_profiles/*.json`.
2. Every profile marked `"sorcerer": true` is added to the discovered sorcerer catalog.
3. Vengeance profiles are loaded from `data/<namespace>/vengeance_profiles/*.json`.
4. A vengeance profile is accepted only when its source is a registered sorcerer entity and its replacement is a registered entity type.
5. On death, the exact source entity ID is resolved to its configured replacement. Unmapped entities do not transform.
6. The generated entity is tagged to prevent recursive vengeance transformations.

## Sorcerer profile

```json
{
  "entity": "arsenalanomaly:example_sorcerer",
  "profile": "arsenalanomaly:example_sorcerer",
  "humanoidAnatomy": true,
  "supportsBleeding": true,
  "bleedingResistance": 0.0,
  "sorcerer": true
}
```

## Matching vengeance profile

```json
{
  "source": "arsenalanomaly:example_sorcerer",
  "replacement": "arsenalanomaly:example_vengeful_curse"
}
```

The replacement must be a registered living entity. Each sorcerer can have its own distinct curse entity and profile. Multiple sorcerers can intentionally share a replacement only when their design calls for the same curse.

## Current repository status

The current Arsenal Anomaly branch registers bandit and police NPCs, but neither is a sorcerer. It currently registers no Arsenal-owned sorcerer or vengeful-curse entity types. The resolver therefore discovers zero mod-owned sorcerers until those entities and their matching data profiles are added. It deliberately does not misclassify JJK entities or ordinary NPCs as Arsenal-owned sorcerers.
