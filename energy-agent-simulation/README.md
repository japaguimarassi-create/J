# Energy Agents — 3D Simulation

A mobile-first, browser-based reinforcement-learning experiment with two independent agents in a bounded 3D arena.

## Neural systems

- Collector: DQN with a 128-input, 256-hidden-unit, 9-action network (35,337 trainable parameters).
- Pursuer: DQN with a 128-input, 64-hidden-unit, 9-action network (8,841 trainable parameters).
- Both agents use epsilon-greedy action selection, an experience replay buffer, a target network and online backpropagation.
- The nine actions are no-op plus eight directional impulses.

## Environment rules

- Arena bounds: 24 × 24 world units.
- Collector reserve: 250 energy units.
- Each non-idle collector impulse costs 1 energy unit.
- Each collected cube gives 1 point and restores 50 energy, capped at 250.
- The pursuer learns to intercept the collector. It has no energy restriction in this baseline so its objective remains active throughout an episode.
- An episode ends on interception, energy exhaustion while stationary, or a 1,800-step limit.

## Run locally

A modern browser with WebGL and internet access is required for the Three.js modules loaded from jsDelivr.

```bash
cd energy-agent-simulation
npm test
npm run check
```

Open `index.html` through a static local server, for example `npx serve .`.

## Tripo 3D assets

The scene uses procedural 3D shapes until Tripo models are generated. To generate the collector drone, pursuer drone and energy cube:

1. Add a repository Actions secret named `TRIPO_API_KEY`.
2. Open **Actions → Generate Tripo 3D assets → Run workflow**.
3. Select the Tripo P Series model and face limit.
4. The workflow generates and commits three GLB files in `public/models/`.

The P Series is used because Tripo documents it for low-poly assets with clean topology and real-time use. The API key is only read by GitHub Actions and is never stored in the repository.

## GitHub deployment

The `Publish Energy Agent Simulation` workflow publishes this folder to GitHub Pages when manually run or when the simulation branch changes. Repository Pages must allow GitHub Actions deployments.
