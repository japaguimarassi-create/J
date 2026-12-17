# MORSE-256 Neural Research Workspace

Mobile-first static research interface for the `morse-256-training` branch.

## Interface

- Unified navigation for overview, training workspace, neural architecture, curriculum, evaluations, performance, checkpoints, history, logs, conversation lab, and settings.
- Responsive sidebar drawer on phones, compact navigation on desktop, and local accessibility preferences.
- Interactive architecture component inspector based on the actual six-layer MORSE-256 model.
- Training timeline, workflow history, expandable workflow event metadata, and artifact inventory.
- SVG metric charts populated only from imported JSONL records.
- Local import of `metrics.jsonl`, `stage2_metrics.jsonl`, and `stage2_status.json`.

## Live data

The browser reads public GitHub Actions metadata for the MORSE-256 stage-one workflow, stage-two workflow, job steps, and non-expired artifacts. Automatic refresh is intentionally limited to six minutes to respect the unauthenticated GitHub API rate limit.

Training metrics and stage-two status files are imported locally in the browser. They are not uploaded. The dashboard does not infer completed tasks from workflow duration or successful CI checks.

## Operational boundaries

- The current model is a Morse sequence encoder/decoder: six GRU layers, hidden size 256, 261-entry embedding, LayerNorm, and four output logits.
- AdamW and supervised cross-entropy are used by the trainers. The first-stage trainer also includes an approximate policy-gradient term; adversarial prompts are used in both stages.
- The trainer does not currently publish live in-memory question state, failed-task counts, per-domain evaluation scores, regression baselines, or a general-purpose inference/chat API. The UI labels these as unavailable or planned.
- The architecture diagram is a structural schematic, not a live visualization of weights or activations.
- Checkpoint restore and model comparison are not exposed as dashboard actions. Artifact links open the corresponding GitHub Actions run.

## Hosting

The static site is deployed by the existing GitHub Pages workflow at `/morse-dashboard/`. That workflow remains on the default branch to preserve Pages permissions. Dashboard source and training code remain on `morse-256-training`; training workflows are not modified by the UI reconstruction.
