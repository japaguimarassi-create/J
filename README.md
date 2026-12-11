# Energy Agents — Experimental Simulation

This branch contains a browser-based 3D reinforcement-learning simulation with two autonomous agents:

- **Collector:** DQN 128 → 256 → 9; gathers energy squares and avoids interception.
- **Pursuer:** DQN 128 → 64 → 9; learns to intercept the collector.

The collector starts with 250 energy units. Each impulse spends 1; each collected square adds 1 point and restores 50 energy, capped at 250.

## Project

Open the [simulation source](energy-agent-simulation/README.md) or browse the [application files](energy-agent-simulation/).

The project includes a reproducible 25,000-step starter checkpoint, a 30-seed benchmark, local training, checkpoint import/export, a 3D scene, and optional Tripo P Series model generation.

## Run

```bash
cd energy-agent-simulation
npm run verify
npx serve .
```

This is an experiment, not a game. The model results are preliminary and tied to the benchmark seeds documented with the checkpoint.
