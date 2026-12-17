# MORSE-256 Training Control

Static monitoring dashboard for the `morse-256-training` branch.

## What it monitors

- GitHub Actions runs for stage one and advanced benchmark checks on this branch, plus the stage-two training workflow orchestrated from the repository default branch.
- Real job steps and their status, run duration, and recent execution history.
- MORSE-named artifacts published by Actions, linked to the run page for download.
- Local import of `metrics.jsonl`, `stage2_metrics.jsonl`, and `stage2_status.json` to plot measured loss, reward, token accuracy, round and presentation progress.

## Hosting

The site is static and designed for GitHub Pages. It does not require a continuously running server. The Pages workflow packages the existing PyRunner site at the root and publishes this dashboard under `/morse-dashboard/`.

## Data and limitations

The public GitHub REST API is read directly by the browser. Refreshing is rate-limited to reduce anonymous API usage. Training data files are downloaded from the Actions artifact page and imported locally; they are not uploaded. The dashboard does not fabricate training progress: without a stage-two status file, advanced rounds remain unconfirmed. The stage-two workflow is stored on the default branch but checks out the model code from this training branch. A successful advanced benchmark check is not the same as a completed stage-two training run.

Loss, reward, and token accuracy are diagnostic metrics, not proof of general reasoning ability. Checkpoints are binary model/optimizer states and cannot be previewed as text.

The Pages deployment workflow is kept on the repository default branch so GitHub Pages deployment permissions remain compatible with the existing Pages environment. The dashboard source code and monitoring logic remain on this MORSE-256 training branch. After the dashboard checks pass, that workflow publishes this folder under `/morse-dashboard/` while retaining the existing PyRunner site at the root.
