# ANIMA-256 Studio

Mobile-first animation workspace for pixel art, character identity sheets, storyboard planning and device-native narration.

## Status

This is a functional browser-based foundation, not a trained generative AI. The Pixel Lab draws 32×32 sprites frame by frame and exports PNG spritesheets. Character profiles are stored in browser localStorage. Voice Studio uses device/browser Speech Synthesis voices; it does not clone voices or export MP3. Storyboard planning is deterministic and clearly labeled as a local planner.

The ANIMA-CORE architecture is a 256-dimensional, 64-block Transformer with eight specialist output heads. The PyTorch model can be instantiated and its parameter count checked, but no trained checkpoint or image/video/audio generation model is included. The coordinator is not a replacement for dedicated image, video, motion and speech generators.

## Run on Android

Open `site/index.html` in a modern browser, or serve the static files:

```sh
cd anima-256
python -m http.server 8000 --directory site
```

Visit `http://127.0.0.1:8000`.

## Training prototype

Requires Python 3.11+ and PyTorch. A CPU dry-run validates the original seed corpus and model configuration:

```sh
python -m pip install -r training/requirements.txt
python training/train.py --dry-run
```

The 64-block model is intentionally guarded. Passing `--confirm-heavy` checks for CUDA and at least 8 GiB free GPU memory, then stops because the multimodal objectives and training loop are not implemented yet. This prevents a fake training run.

The seed corpus contains original synthetic examples only. Do not add copyrighted anime frames, commercial 3D models, character sheets or voice recordings unless you have the rights and relevant consent. Keep manifests with source, license, permitted uses and consent status.

## GitHub Pages

The validation workflow runs on pushes to `anima-256-foundation`. To deploy, set repository variable `ANIMA_PAGES_ENABLED=true` under Settings → Secrets and variables → Actions → Variables, then select **GitHub Actions** as the Pages source under Settings → Pages. You can also run the workflow manually.

## Architecture

- Browser app: pixel editor, character library, storyboard and speech preview.
- ANIMA-CORE: multimodal coordinator; eight heads define typed outputs.
- Specialist generators: future integrations for image, video, 2D/3D motion, voice and sound.
- Dataset pipeline: provenance and licensing; no automatic ingestion of protected character assets.

The 256×64 design is an architecture choice, not a capability guarantee. Model quality depends on data, objectives, pretrained specialists, inference hardware and evaluation.
