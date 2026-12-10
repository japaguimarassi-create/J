# Energy Agents — 3D Simulation

A mobile-first, browser-based reinforcement-learning experiment with two autonomous agents in a bounded 3D arena. This is a simulation, not a game.

## Neural systems

- Collector: DQN with a 128-input, 256-hidden-unit, 9-action network (35,337 trainable parameters).
- Pursuer: DQN with a 128-input, 64-hidden-unit, 9-action network (8,841 trainable parameters).
- Both agents use epsilon-greedy action selection, experience replay, a target network and online backpropagation.
- The nine actions are no-op plus eight directional impulses.

## Environment rules

- Arena bounds: 24 × 24 world units.
- Collector reserve: 250 energy units.
- Each non-idle collector impulse costs 1 energy unit.
- Each collected square gives 1 point and restores 50 energy, capped at 250.
- The pursuer learns to intercept the collector. It has no energy restriction in this baseline so its objective remains active throughout an episode.
- An episode ends on interception, energy exhaustion while stationary, or a 1,800-step limit.

## Run locally

A modern browser with WebGL and internet access is required for the Three.js modules loaded from jsDelivr.

```bash
npm test
npm run check
```

Open `index.html` through a static local server, for example `npx serve .`.

## Tripo 3D assets

The scene uses procedural shapes until Tripo models are generated. The generator creates three GLB assets: collector sphere, pursuer sphere and energy square.

The Tripo API key is never committed to the repository. Add a repository Actions secret named `TRIPO_API_KEY` before triggering generation.

To generate the assets from the isolated GitHub branch:

1. Add `TRIPO_API_KEY` under **Settings → Secrets and variables → Actions**.
2. In **Settings → Pages**, set the deployment source to **GitHub Actions**.
3. On branch `mini-ai-energy-simulation-v1`, create and commit an empty file at `energy-agent-simulation/.generate-tripo-models`.
4. GitHub Actions generates the three GLB files, commits the outputs to the branch and deploys the simulation to Pages.

The generation workflow selects Tripo's P Series for low-poly, real-time assets. It makes asynchronous API requests and polls each task until the resulting model URL is available.

## GitHub source and deployment

The project source is now extracted into this branch. To publish the current procedural simulation without waiting for Tripo models, create and commit `energy-agent-simulation/.deploy` on the same branch. The Pages workflow validates the project and deploys it. Repository Pages must be configured to use GitHub Actions.

The Actions workflows also define `workflow_dispatch`. GitHub only supports manually dispatching a workflow when its workflow file exists on the repository's default branch; the marker-file push triggers above are provided so this experimental branch can be used without modifying `main`.
