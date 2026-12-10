import test from "node:test";
import assert from "node:assert/strict";
import { DenseQNetwork, DQNAgent, ReplayBuffer } from "../src/neural.js";

test("main network has the requested 128 by 256 architecture", () => {
  const network = new DenseQNetwork(128, 256, 9, 7);
  assert.equal(network.parameterCount, 128 * 256 + 256 + 256 * 9 + 9);
  assert.equal(network.predict(new Float32Array(128)).length, 9);
});

test("smaller pursuer network has fewer trainable parameters", () => {
  const main = new DenseQNetwork(128, 256, 9, 7);
  const pursuer = new DenseQNetwork(128, 64, 9, 8);
  assert.ok(pursuer.parameterCount < main.parameterCount);
  assert.equal(pursuer.parameterCount, 128 * 64 + 64 + 64 * 9 + 9);
});

test("training updates network weights", () => {
  const network = new DenseQNetwork(128, 16, 9, 10);
  const before = network.w1[0];
  network.trainOne(new Float32Array(128).fill(0.25), 2, 1.5, 0.01);
  assert.notEqual(network.w1[0], before);
});

test("replay buffer samples and respects its capacity", () => {
  const buffer = new ReplayBuffer(2);
  const state = new Float32Array(128);
  buffer.push({ state, action: 0, reward: 1, nextState: state, done: false });
  buffer.push({ state, action: 1, reward: 2, nextState: state, done: false });
  buffer.push({ state, action: 2, reward: 3, nextState: state, done: true });
  assert.equal(buffer.length, 2);
  assert.equal(buffer.sample(2).length, 2);
});

test("DQN decreases exploration and stores experiences", () => {
  const agent = new DQNAgent({ inputSize: 128, hiddenSize: 12, seed: 3, replayCapacity: 8 });
  const state = new Float32Array(128);
  agent.remember({ state, action: 0, reward: 1, nextState: state, done: false });
  assert.ok(agent.epsilon < 1);
  assert.equal(agent.memory.length, 1);
});
