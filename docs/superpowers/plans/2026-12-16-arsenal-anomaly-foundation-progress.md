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


## 2026-12-17 implementation continuation

- Added modular medical treatment rules and the registered Bandage and First Aid Kit items. Bandages reduce bleeding and shock; first-aid kits stop bleeding, restore blood reserve and reduce shock. Both can be used on the player or another supported living entity.
- Added English and Brazilian Portuguese item names and treatment feedback, item models and two crafting recipes.
- Added regression assertions for medical stabilization, recovery thresholds and the rule that minor treatment cannot force an incapacitated patient awake.
- Added PoliceAidGoal: Police NPCs search a 24-block area for incapacitated supported players, path toward the nearest patient, stabilize them, notify them and apply a short patient-side aid cooldown to prevent multiple officers repeatedly treating the same person.
- Added server-configurable fatal exsanguination. When a supported entity's blood reserve reaches zero and the setting is enabled, the injury system applies lethal damage.
- Corrected firearm reload accounting: each ammunition item now loads one round, partial magazines are supported, multiple inventory stacks are consumed as needed, and creative players can fill magazines without ammunition.
- Updated the mod README, architecture status and adapter guide to match implemented behavior and clearly distinguish profile recognition from full JJK/DragonMineZ gameplay integration.
- Validation status: the latest successful Forge build remains Actions run 49954598534 at commit 0ac66828fe0be43f9937c33e2bf272b534ac51de. No workflow run is currently attached to the newer medical/rescue/exsanguination commits, so these latest Forge-facing additions are not yet compile-verified or game-tested. A direct container clone attempt was blocked by unavailable DNS; do not report the newer source as build-approved.
- Remaining high-value work: dedicated weapon and medical textures/models; true per-region persistent wounds and precise hit volumes; synced injury/ammunition HUD; arrest, backup and casualty transport; verified external JJK/DragonMineZ mechanics; canonical/generated vengeance pipeline; and an in-game multiplayer test matrix.


## Additional polish — 2026-12-17

- Medical supplies now also restore a small amount of Minecraft health, and police stabilization removes the downed movement/weakness effects when the patient crosses the recovery thresholds.
- Added a configurable, server-delivered action-bar injury indicator with blood percentage, bleeding per second, shock percentage and consciousness state. English and pt-BR translations are included.
- Added firearm item tooltips for current magazine rounds, magazine size, damage, range and ammunition category.
- Ran a local Java 21 verification harness over the pure injury domain classes: medical stabilization, incomplete-treatment safeguards and critical-region bleed-out assertions passed. This was a focused logic check, not a Forge compilation.
- Full Forge build remains unverified for commits after 0ac66828fe0be43f9937c33e2bf272b534ac51de; no new GitHub Actions run is attached to the current branch head.


## Weapon handling — 2026-12-17

- Extended WeaponSpec with a validated spread angle (0–15 degrees) and assigned differentiated values to all 12 weapons. The bolt-action sniper has the narrowest cone; shotguns and automatic weapons receive wider cones.
- Hitscan direction now samples a uniform point within a circular angular cone, avoiding square-distribution corner bias. Spread is also displayed in the item tooltip.
- WeaponCatalogTest now validates every spread value and asserts that the sniper rifle is more accurate than the pump shotgun.
- A fresh Forge Actions run was observed starting for commit 3f0719e66b73b75acee66de6979ec537d59f378b (run 50041750136). The run was in progress at the time of this ledger update; no success or failure is claimed yet.


## Regional trauma system — 2026-12-17

- Expanded the hit resolver to distinguish left/right arms, thighs, legs and feet from height plus lateral impact position. Unknown/non-humanoid anatomy still falls back to generic damage.
- Added persistent per-region trauma scores in entity NBT, capped per region, with total trauma tracking and a deterministic highest-severity-first treatment reducer.
- Leg trauma now reduces movement speed; arm/hand trauma increases effective firearm spread. Action-bar injury status now includes total regional trauma.
- Bandages and first-aid kits reduce regional trauma in addition to treating bleeding, blood reserve, shock and health. Police stabilization repairs some trauma; full bed recovery clears all regional trauma.
- Corrected critical-region bleed-out arithmetic so the configured duration remains exact even with bleeding resistance and global multipliers. Added a regression test that checks just before and at the configured expiration time.
- Added tests for left/right arm, leg and foot hit mapping. Local Java 21 assertion harness passes medical stabilization, partial-treatment safeguards, exact modified critical bleed-out timing, region mapping and 12-weapon balance validation.
- The Forge workflow currently associated with commit 32332e88c1ec5ed159972811c380c000a2823754 was active during development, but later regional-trauma changes were pushed afterward. The newest branch head still requires a fresh successful Forge CI run; no game-runtime validation has been performed.


## Datapack vengeance framework — 2026-12-17

- Added a validated `VengeanceRule` (source entity ID → replacement entity ID), immutable datapack registry, and `vengeance_profiles` JSON reload listener.
- Added server-side `LivingDeathEvent` handling at low priority. Exact configured source entities spawn a registered living replacement after death, preserving the source custom name. The engine avoids recursive transformations, checks loaded chunks only, and searches nearby collision-free positions before spawning.
- Added server toggle `vengeanceEnabled`; no mapping is bundled, so the feature is inert unless a datapack explicitly configures an exact source/replacement pair.
- Added a datapack example and documented that canonical JJK eligibility is still not inferred: the current provider does not yet validate cursed energy, techniques, sorcerer/user status or a character's specific vengeance condition. Exact Jujutsu Craft source/replacement IDs must be verified before a default mapping is added.
- Added core verification for rule validation and registry lookup. The latest pure Java harness continues to pass medical treatment, exact critical bleed-out timing, left/right impact-region mapping and all 12 weapon catalog invariants.
- This framework has not yet been Forge-build verified or tested in-game. The last green Forge CI still predates the newest source additions; a fresh workflow result is required before release.


## Weapons, NPC combat and emergency extraction — 2026-12-17

- Added a semi/full-auto firing mode flag to each WeaponSpec. The machine pistol, SMGs, AK-pattern rifle, modular rifle and LMG now fire continuously while held; pistol, revolver, shotguns, battle rifle and bolt sniper remain semi/manual. Automatic fire respects per-weapon cooldowns and stops at an empty magazine.
- Added catalog assertions for firing-mode assignments. English and Brazilian Portuguese firing-mode labels are present.
- Pump-action shotgun now fires eight individual hitscan pellet rays per shell; double-barrel fires ten. Each pellet uses a share of the weapon's configured damage, so the shell has a controlled total damage budget.
- Added faction firearm behavior for NPCs: bandits use the AK-pattern profile, police use the modular-rifle profile, both maintain NBT magazines, reload after emptying, respect line of sight/range and damage the nearest living target along a block-obstructed ray. Their muzzle/impact effects use server-side particles.
- Bandits now spawn with leather armor and an AK-pattern firearm; Police spawn with iron armor and a modular rifle. The client renderer draws armor and an explicit ItemInHandLayer so equipment is visibly rendered.
- Added delayed safe extraction for incapacitated server players. After the configured default 90 seconds, the system checks the saved respawn location and then the world spawn, searching nearby loaded chunks only. It requires dry feet/head space, a solid floor, world-border inclusion, no collision and no nearby monsters. A failed search schedules a retry rather than forcing a teleport.
- Added config values for extraction enablement, delay and restored blood reserve; safe-extraction notices and firearm reload/tooltips are localized in English and pt-BR.
- The previous Forge CI at Actions run 50045797695 completed successfully and published artifact arsenal-anomaly-1.20.1-forge (92,747 bytes). It validates the branch at commit 7bd2aceb34dc0c72c3135aa4a28119edf3a4f3a4, before the newly added ItemInHandLayer and automatic-fire implementation.
- A newer workflow was triggered for those source changes and was visible as run 50046422440 (run 182) while in progress; subsequent README/architecture documentation commits followed. The current branch head still requires a final green CI result after those commits. No in-game or multiplayer validation is claimed.
