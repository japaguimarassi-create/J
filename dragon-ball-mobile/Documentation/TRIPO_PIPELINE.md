# Tripo 3D production pipeline

Official documentation: https://developers.tripo3d.com/en/docs/introduction

Tripo API v3 supports text/image/multiview-to-3D, texturing, segmentation, retopology, rig checks, rigging and animation retargeting.

## Initial configuration
- Geometry model: v3.1-20260211.
- Mobile face budget: 10k–50k triangles by asset role.
- Hero character starting budget: 20k–30k before retopology and LOD creation.
- Texture quality: standard during iteration; detailed only for approved hero assets.
- PBR enabled where useful; auto-size enabled for world-scale output.
- GLB for initial review.

Never import the H-series maximum geometry directly into the mobile runtime.

## Process
1. Select asset ID and approved references.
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
