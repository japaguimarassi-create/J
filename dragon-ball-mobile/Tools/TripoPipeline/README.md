# Tripo asset pipeline

This utility uses Tripo API v3. Generation is manual because each request can consume credits. Do not run paid generation on every GitHub push.

Requirements: Python 3.10+, requests, a Tripo API key in TRIPO_API_KEY, and permission to generate the requested subject and use supplied references.

Install:
~~~bash
python -m pip install -r requirements.txt
~~~

Generate a mobile environment asset:
~~~bash
export TRIPO_API_KEY="YOUR_KEY"
python generate.py --model P1-20260311 --prompt "A stylized realistic rocky mountain outcrop for a mobile 3D action RPG, clean topology, natural stone strata" --output ../../Game/Assets/Art/Generated/Inbox/mountain_outcrop.glb --face-limit 20000
~~~

For a hero asset that needs native quad topology, inspect the P2 endpoint documentation and use P2 with the appropriate output setting. For the H3.1 quality-first model, set model v3.1-20260211 and keep the high-detail source outside the Android runtime until retopology and LOD generation are complete.

The script submits a text-to-model task, polls the task endpoint and downloads the resulting model plus a metadata sidecar. It fails on API errors, timeouts, missing URLs and incomplete downloads.

Processing:
1. Generate and download promptly; Tripo documents a seven-day output retention window.
2. Preserve the source model in a private asset archive.
3. Inspect scale, normals, materials, UVs and silhouette.
4. Retopologize/decimate and process textures where required.
5. Rig-check before humanoid rigging.
6. Retarget approved animations.
7. Import the optimized model into Unity.
8. Create LODs, colliders and platform-specific texture compression.
9. Record provenance and license.

AI-generated models require visual review, topology cleanup, skeleton validation, weight-paint inspection and mobile profiling. Never put API keys in code, assets, screenshots or commits.
