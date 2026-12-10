import test from "node:test";
import assert from "node:assert/strict";
import { applyImpulse, EnergyAgentSimulation, MAIN_MAX_ENERGY, observe } from "../src/simulation.js";

function body() {
  return { x: 0, z: 0, vx: 0, vz: 0, energy: 250 };
}

test("each non-idle collector impulse spends exactly one energy", () => {
  const agent = body();
  assert.equal(applyImpulse(agent, 1, true), true);
  assert.equal(agent.energy, 249);
  assert.equal(applyImpulse(agent, 0, true), false);
  assert.equal(agent.energy, 249);
});

test("collector cannot impulse with an empty energy reserve", () => {
  const agent = body();
  agent.energy = 0;
  assert.equal(applyImpulse(agent, 1, true), false);
  assert.equal(agent.vx, 0);
});

test("observation vector always has 128 finite values", () => {
  const simulation = new EnergyAgentSimulation(42);
  for (const role of ["collector", "pursuer"]) {
    const observation = observe(simulation.state, role);
    assert.equal(observation.length, 128);
    assert.ok(Array.from(observation).every(Number.isFinite));
  }
});

test("simulation uses the larger collector and smaller pursuer networks", () => {
  const simulation = new EnergyAgentSimulation(43);
  const stats = simulation.getStats();
  assert.equal(stats.energy, MAIN_MAX_ENERGY);
  assert.equal(stats.collectorParameters, 128 * 256 + 256 + 256 * 9 + 9);
  assert.equal(stats.pursuerParameters, 128 * 64 + 64 + 64 * 9 + 9);
});

test("simulation advances both agents and emits finite metrics", () => {
  const simulation = new EnergyAgentSimulation(44);
  for (let i = 0; i < 20; i++) simulation.step({ explore: true, train: false });
  const stats = simulation.getStats();
  assert.equal(stats.totalSteps, 20);
  assert.ok(Number.isFinite(stats.energy));
  assert.ok(stats.energy <= MAIN_MAX_ENERGY);
});

test("collecting a square adds one point and restores fifty energy", () => {
  const simulation = new EnergyAgentSimulation(45);
  simulation.state.collector = { x: 0, z: 0, vx: 0, vz: 0 };
  simulation.state.pursuer = { x: 9, z: 9, vx: 0, vz: 0 };
  simulation.state.pickup = { x: 0.1, z: 0.1 };
  simulation.state.energy = 150;
  simulation.collectorBrain.chooseAction = () => 0;
  simulation.pursuerBrain.chooseAction = () => 0;
  const result = simulation.step({ explore: false, train: false });
  assert.equal(result.collected, true);
  assert.equal(simulation.state.score, 1);
  assert.equal(simulation.state.energy, 200);
});

test("collector energy recovery is capped at the 250-unit reserve", () => {
  const simulation = new EnergyAgentSimulation(46);
  simulation.state.collector = { x: 0, z: 0, vx: 0, vz: 0 };
  simulation.state.pursuer = { x: 9, z: 9, vx: 0, vz: 0 };
  simulation.state.pickup = { x: 0.1, z: 0.1 };
  simulation.state.energy = 240;
  simulation.collectorBrain.chooseAction = () => 0;
  simulation.pursuerBrain.chooseAction = () => 0;
  simulation.step({ explore: false, train: false });
  assert.equal(simulation.state.energy, 250);
});

test("pursuer ends an episode after intercepting the collector", () => {
  const simulation = new EnergyAgentSimulation(47);
  simulation.state.collector = { x: 0, z: 0, vx: 0, vz: 0 };
  simulation.state.pursuer = { x: 0.2, z: 0, vx: 0, vz: 0 };
  simulation.state.pickup = { x: -8, z: -8 };
  simulation.collectorBrain.chooseAction = () => 0;
  simulation.pursuerBrain.chooseAction = () => 0;
  const result = simulation.step({ explore: false, train: false });
  assert.equal(result.captured, true);
  assert.equal(simulation.state.done, true);
  assert.equal(simulation.getStats().totalCaptures, 1);
});
