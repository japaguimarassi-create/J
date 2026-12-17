# SDD ledger — plan: docs/superpowers/plans/2026-12-16-arsenal-anomaly-foundation.md

Pre-flight: Task 2 produces the injury domain types consumed by Task 3; signatures are aligned. Task 4 is independent except that ModItems consumes WeaponCatalog and WeaponSpec; those IDs and names match the catalog.

Ruling: repository root is already associated with the unrelated Cursed Collision project and contains no Gradle workspace — the mod is isolated under mods/arsenal-anomaly to avoid collisions. Cost if wrong: a separate subproject adds one directory of navigation.

Ruling: execution container has no DNS/network access and no Gradle installation — GitHub Actions is the authoritative Forge build environment; pure Java domain logic is additionally checked with local javac. Cost if wrong: issues in Forge integration may only be found by CI.

Ruling: use dependency-free Java assertion tests instead of JUnit — this allows the core logic to be compiled and executed locally without downloading test dependencies, while the same runner is invoked by Gradle. Cost if wrong: less integration with IDE test discovery.

Task 1: workspace files, Forge metadata, mod entry point and CI workflow created. Initial CI run failed because WeaponCatalog.java was not created in the first file batch; the missing file was added in commit ab9fa4f8f9dd4672212f0ffcf708765361133b0a. Awaiting a post-fix CI result.

Task 2: injury model, wound severity, region fallback, blood clamping, bleeding, shock and consciousness rules implemented. Local Java 17 compile and assertion runner passed after the critical-region bleed-out test was added and implemented.

Task 3: entity profiles, explicit vanilla humanoid profile registration, persistent injury storage and server-side Forge events implemented. Forge CI compilation pending.

Task 4: twelve unique weapon specs, four ammo types, twelve registered items, magazine/reload/hitscan behavior, combat creative tab, item translations, 16 original pixel-art icons and four ammunition recipes added. Forge CI compilation pending.

Ruling: the current hit-region resolver uses vertical hit position only and maps to coarse head/chest/abdomen/pelvis/leg/foot zones — it does not infer heart, neck or individual arm zones from the vanilla bounding box. Cost if wrong: hit-region fidelity is lower until multipart anatomical hitboxes are implemented.



Follow-up implementation: downed-state restrictions, bed recovery and faction NPCs were added after the initial foundation. Players with an incapacitated injury state receive strong movement slowdown and weakness, cannot attack or use items, and can recover through a bed interaction when server configuration allows it. Bed recovery stops bleeding, clears shock and restores the configured blood reserve. Bandit and Police entity types now have spawn eggs, humanoid renderers, faction-aware target selection and retaliation behavior. Their current visuals use default player skins and their combat is melee-only; custom uniforms, ranged police equipment and arrest/rescue behaviors are not implemented.

Universal compatibility runtime: profile providers can be registered by native adapters, and datapack JSON files under `data/<namespace>/entity_profiles/` can override bundled profiles. The currently implemented profile fields are humanoid anatomy, bleeding support and bleeding resistance. Expanded energy, regeneration, transformation and death-policy fields plus JJK/Dragon Ball native adapters remain outstanding.

Regression fix: injury ticking now evaluates configured blood and shock incapacitation thresholds even when active bleeding is zero. A dedicated assertion covers this case. Current Forge CI run for commit c3cd3ec5c1b315dfd8380a2d156bdbe2bbc24624 is pending/running; the earlier successful Forge build predates these follow-up additions and does not validate them.


NPC presentation update: two original 64x64 Minecraft player-skin textures were created and committed at `assets/arsenalanomaly/textures/entity/bandit.png` and `police.png`. The client renderer now selects the faction-specific skin instead of the generic default skin.

CI correction: the first full compile of the extended code found four Java type errors: spawn eggs were passed RegistryObject wrappers instead of resolved EntityTypes, and target predicates were inferred as LivingEntity. Both call sites were corrected using `.get()` and safe `instanceof` narrowing. The corrected head is being built now; do not treat the previous failed compile as a final result.


Optional franchise adapters added: DragonMineZ is identified by mod ID `dragonminez`; its adapter uses reflection against the documented public StatsCapability/StatsData/Character/Resources surface so the base mod has no hard dependency. It reads race, active form, Ki and stamina values when available and currently uses race only for injury-profile selection. Jujutsu Craft is identified by the `jujutsucraft` namespace; the profile provider maps player characters and recognized cursed-spirit registry-name patterns to conservative injury profiles. Neither adapter yet changes external damage mitigation, consumes external energy, reads cursed-energy reserves, or creates canonical/generated vengeance entities. The latest DragonMineZ adapter build run remained in progress when this ledger was updated; the earlier successful run validates the base, NPC, downed recovery and datapack-profile runtime, not the newly added reflection adapter.
