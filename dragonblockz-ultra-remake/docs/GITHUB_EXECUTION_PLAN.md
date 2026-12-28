# DBZ-UR GitHub-first execution plan

## Repository and protected scope

- Repository: `japaguimarassi-create/J`
- Stable integration branch: `dragonblockz-ultra-remake-1.20.1`
- Current work branch: `dbzur/github-first-execution`
- The default branch `main` is out of scope and must not be modified.
- All code, assets, documentation, issues, pull requests, CI builds and release artifacts must remain in this GitHub repository.
- Integrate through reviewed pull requests. Do not force-push, rewrite history or delete unrelated branches.

## Verified baseline

The integration branch currently contains:
- 49 Java files in the DBZ-UR source/test tree (including 11 JUnit test files).
- 1,222 resource files in the DBZ-UR project subtree.
- 911 JSON mechanics definitions across 13 catalog categories.
- A generated-asset pipeline and a Forge 1.20.1 / Java 17 Gradle build.
- A GitHub Actions workflow that runs texture generation, Gradle build/tests, catalog validation, visual-file validation and uploads a JAR artifact.

The latest observed run on the integration branch is workflow run 46464213119, completed successfully for commit 0f62eb81cadf1b8ab3badaa6c7154bd1963379a9. This is historical CI evidence, not proof that the current PR branch or a Minecraft client/server has been tested.

## Confirmed gameplay gaps from the repository's code audit

1. Class definitions exist but are not connected to a complete class-selection/progression service.
2. Race selection is repeatable and can refill Ki/stamina; character creation needs a server-authoritative transaction and a deliberate reselection policy.
3. Technique execution currently selects the nearest eligible target and applies generic direct damage; technique-specific projectile, beam, explosion, barrier, movement and multi-hit behaviors are not implemented.
4. Technique cooldowns are process-local and are cleared on logout.
5. Actor profiles share one general-purpose entity and basic behavior; faction tactics, boss phases and complete master/quest state machines remain incomplete.
6. The Dragon Ball ledger records seven positions and collections, but physical orb entities, world distribution, radar, summoning, dragons and wishes are not a complete gameplay loop.
7. Planet records and a planetary visual entity do not yet provide planet dimensions, surface generation, spaceflight, landing or environmental survival.
8. Mission/event JSON definitions are data, not a complete quest/saga runtime.
9. Client startup, dedicated-server startup, rendering and real multiplayer behavior still require explicit in-game validation.

## Required implementation order

### Gate 0 — CI and branch safety
- Keep all work on this branch and open a draft PR to `dragonblockz-ultra-remake-1.20.1`.
- Ensure PRs run the existing Forge build and test workflow.
- Preserve `main` and all unrelated projects.

### Gate 1 — Character creation and progression integrity
- Implement one atomic server-side character creation transaction.
- Integrate class selection and class modifiers.
- Validate race/class IDs against the datapack catalog.
- Prevent free resource refills from race switching.
- Define whether and how identity respec is allowed.
- Preserve and migrate existing NBT saves.
- Add tests for duplicate creation, invalid IDs, respec policy, resource conservation, save/load and packet abuse.

### Gate 2 — First complete combat vertical slice
- Implement one melee action and one Ki projectile end-to-end.
- Use server-side aim/range/line-of-sight validation.
- Charge resources atomically and enforce cooldowns server-side.
- Add a typed technique effect dispatcher; do not make every technique a generic direct hit.
- Synchronize projectile state and visual feedback to clients.
- Test single-player, two-player multiplayer, relog and dedicated server.

### Gate 3 — Transformations and mastery
- Connect transformation data to actual state transitions, resource drain, mastery, race/class compatibility, effects and persistence.
- Test invalid transitions, insufficient resources, death, relog and dimension travel.

### Gate 4 — Masters, quests and saga slice
- Implement one master, lesson progression, one quest chain and a server-validated reward.
- Add objective state, prerequisites, persistence, party rules and failure/retry handling.

### Gate 5 — Physical Dragon Ball loop
- Connect the existing authoritative ledger to physical entities/items.
- Implement world placement, uniqueness, radar, collection, seven-orb summon, dragon interaction, validated wishes and cycle reset.
- Keep the ledger authoritative; entity state alone must never grant a wish.

### Gate 6 — Planetary exploration slice
- Implement one fully playable destination first: dimension, terrain/biome, travel route, landing, survival conditions and return.
- Only expand to more planets after the first destination passes client/server tests.

### Gate 7 — NPCs, bosses, vehicles and campaign expansion
- Add role-specific NPC state machines, masters, factions, boss phases, quests, ships and saga content incrementally.
- Bound AI tick costs and preserve server authority.

## Visual art acceptance gate — mandatory

The current repository's PNG generator is procedural and creates geometric UV blocks, face pixels, palette combinations and deterministic decorative noise. Those files are useful as a pipeline/bootstrap baseline, but their existence or passing dimension checks does NOT prove that the art is production-quality or faithful to the Dragon Ball visual language.

The user's explicit art direction is binding:
- No ugly, generic, randomly decorated or uncanny player skins.
- No random noise/speckle as a substitute for intentional pixel art.
- No generic faces or hair silhouettes presented as finished Saiyan/Namekian/Arcosian/Majin designs.
- Character proportions, hair silhouettes, clothing panels, armor, facial details and transformation differences must be reviewed against authorized visual references.
- Use original hand-authored assets or third-party assets with explicit, verified redistribution rights.
- Do not scrape or redistribute official Dragon Ball anime/manga/game images, DBC/JRMCore files or proprietary resource packs without permission.
- DragonMineZ is GPL-3.0 at repository level, but verify per-file provenance and third-party notices before reusing any asset. If GPL-covered source/assets are incorporated, comply with GPL-3.0, preserve notices, mark modifications and ensure the combined distribution's licensing is compatible.
- Every imported asset must have a manifest entry: source URL, creator, exact license, attribution text, modification status and destination path.
- Keep temporary/procedural placeholders clearly labeled as development placeholders; do not call them final skins.
- Add a visual review checklist and a rendered preview/contact sheet to each art PR. Automated checks must validate dimensions/alpha/UV layout, while human visual review validates appearance.

## Definition of done for any feature

A feature is complete only when:
1. Its implementation exists and is wired into the actual game lifecycle.
2. Its server-side validation and client synchronization are correct.
3. Its data survives save/load, relog and relevant lifecycle transitions.
4. Unit/integration tests pass.
5. The Forge Gradle build passes on Java 17.
6. Client and dedicated-server launch tests pass where the feature affects them.
7. Multiplayer behavior is exercised where relevant.
8. Documentation describes only verified behavior.
9. No critical/high regression remains open.

Never claim the entire mod is complete based only on source files, JSON definitions, generated PNG counts or a successful Gradle build.

## Current status

This file records the execution plan and audit baseline only. It does not claim that the gameplay gaps above have already been fixed. The next implementation target is Gate 1, followed by the first complete combat vertical slice.
