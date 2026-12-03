# Tripo 3D production pipeline

Official documentation:
- https://developers.tripo3d.ai/en/docs/introduction
- https://developers.tripo3d.ai/en/docs/models-and-versions

Tripo API v3 supports text/image/multiview-to-3D, texturing, segmentation, retopology, rig checks, rigging and animation retargeting.

## Model selection for this mobile project

- P1-20260311: default for mobile props, environment pieces and common assets; low-poly-oriented generation, face budget 50–20,000.
- P2-20260801: native quad topology for game characters and hard-surface assets; target no more than 50,000 triangles or 25,000 quads for this initial pipeline.
- v3.1-20260211 (H3.1): high-fidelity source generation for hero assets when a later retopology pass is planned. Do not send raw H3.1 output directly into the Android runtime.

The default script uses P1. It supports P2 and H3.1 as explicit choices. Output format and task-specific options must be validated against the selected model.

## Initial budgets

- Common mobile prop: up to 20k faces.
- Hero model: start with 20k–50k runtime triangles after cleanup, not at generation time.
- Character LOD0: project target 15k–25k triangles.
- LOD1: 8k–12k.
- LOD2: 2k–5k.
- Character textures: 512–1024 pixels in the first slice.
These are production budgets to profile, not Tripo's maximum capabilities.

## Process
1. Select asset ID and approved reference package.
2. Record source, permission and continuity.
3. Generate and poll the asynchronous task.
4. Download before the documented seven-day retention window ends.
5. Archive the untouched source file privately.
6. Review silhouette, scale, normals, materials and UVs.
7. Segment only independently animated parts.
8. Retopologize and create game-ready topology.
9. Run rig-check before humanoid rigging.
10. Rig and retarget approved animations.
11. Inspect shoulder, hip, elbow, knee, wrist, neck and tail deformation.
12. Create LOD tiers, simplified colliders and mobile texture variants.
13. Import and profile memory, draw calls and GPU cost.

The included Python utility reads TRIPO_API_KEY from the environment. Never put keys in Unity assets, APKs, Git history or logs.

Automated rigging is a first pass, not final approval. Signature attacks, combo chains, transformations and cinematic finishers require authored animation review.

Tripo output licensing does not grant rights to Dragon Ball characters, logos, stories, designs or copyrighted reference images.
