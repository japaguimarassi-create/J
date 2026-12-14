# Character profile runtime — Beta 0.0.1

## Persistent identity

The first runtime character layer stores a profile in the player's persistent Forge NBT data. It is copied when Forge creates a replacement player entity, so the profile survives death/respawn and ordinary world saves.

The profile keeps independent fields:
- primary species and its selected lineage slot;
- optional secondary species and its selected lineage slot;
- hybrid phenotype, only when the ancestry pair is approved;
- class ID;
- profession ID.

Species and lineage are biological identity. Hybrid ancestry is a validated pairing of two species. Class and profession remain independent choices and never create a hybrid skin.

## Commands

- `/originalverse catalog` — list species, their four lineage slots, classes, professions and phenotypes.
- `/originalverse profile` — inspect the saved profile, computed base attributes and the matching skin resource key.
- `/originalverse choose <species_id> <lineage_slot>` — select a pure ancestry; slots are 1–4.
- `/originalverse hybrid <primary_id> <primary_slot> <secondary_id> <secondary_slot> <phenotype>` — select one of the 18 approved directed pairs and one of its four phenotypes.
- `/originalverse class <class_id>` — independently select one of 32 classes.
- `/originalverse profession <profession_id>` — independently select one of 24 professions.
- `/originalverse clear` — remove the profile.

Brigadier suggestions expose valid IDs and compatible secondary species. The server validates all values before saving.

## Attribute preview and phenotype rules

Pure characters use the selected species' vitality, agility and potential values. Hybrids blend both parents:
- balanced: 50% primary / 50% secondary;
- primary-dominant: 70% / 30%;
- secondary-dominant: 30% / 70%;
- rare mutation: 50% / 50%, then vitality −4, agility +2 and potential +4 (each value is clamped to 0–100).

These are currently profile attributes for inspection and future progression hooks. They do not yet alter damage, movement, health, energy, or other combat/gameplay calculations.

## Visual contract and current limit

The profile computes the exact matching texture resource key from the generator's skin catalog. Each hybrid pairing retains four distinct texture resources, with the chosen phenotype determining the key.

This milestone does **not** replace the vanilla player skin renderer. The texture key is saved and reported, but the skin is not automatically drawn on the player yet. A dedicated client-side player-render integration and multiplayer synchronization are still required.

## Runtime catalog source

The build copies the validated JSON catalogs into `data/originalverse/catalogs` inside the mod resources. The Java runtime reads the embedded classes, professions, hybrid compatibility and skin-variant catalogs. A startup contract check rejects missing or inconsistent catalogs rather than silently accepting invalid ancestry or visual IDs.
