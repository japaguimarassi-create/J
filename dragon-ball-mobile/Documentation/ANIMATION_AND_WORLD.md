# Animation and semi-open world bible

## Animation groups

Locomotion: idle, combat idle, walk, sprint, start/stop, turns, jump, fall, land, hover, ascend, descend, accelerate, brake and ground/flight transitions.

Combat: jab, cross, hook, uppercut, charged punches, front/side/roundhouse/rising kicks, guard, parry, dodge, vanish, counter, grapple, throw, knockback and directional hit reactions.

Ki techniques: anticipation, charge, cancel window, energy formation, launch frame, trajectory, collision, impact, recovery, Ki cost, range, interrupt rules, VFX, sound and camera response.

Transformations: pre-pose, aura ramp, environmental response, body/hair material change, expression, transformation animation, final stance, updated combat blends, revert conditions and Ki drain.

Use a shared humanoid skeleton where proportions allow. Keep locomotion in-place for responsiveness; reserve root motion for selected authored combos or cinematic sequences. Separate base locomotion, combat, upper-body techniques and facial/secondary motion.

## Semi-open world
The first Earth slice has a central training valley, visible mountain rim, open flight corridor, small coastal route, compact settlement blockout, mission arena and two points of interest.

Use modular region cells, asynchronous loading, forward preloading during fast flight and conservative acceleration while neighboring cells are unavailable.

## Tripo environment kit
Use Tripo for modular rocks, landmarks, props, ruins and vegetation clusters. Build terrain heightfields and roads using terrain/procedural tools rather than representing an entire region as one imported mesh. Use shared materials, atlases, instancing, simplified collision and LODs.

Every location record needs a stable ID, continuity/period, parent region, coordinates, traversal links, mission anchors, characters/factions, historical state, destruction state, asset IDs and licenses.
