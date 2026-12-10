import { DQNAgent, RandomSource } from "./neural.js";

export const WORLD_LIMIT = 12;
export const MAIN_MAX_ENERGY = 250;
export const ACTIONS = [
  [0, 0],
  [1, 0],
  [Math.SQRT1_2, -Math.SQRT1_2],
  [0, -1],
  [-Math.SQRT1_2, -Math.SQRT1_2],
  [-1, 0],
  [-Math.SQRT1_2, Math.SQRT1_2],
  [0, 1],
  [Math.SQRT1_2, Math.SQRT1_2]
];

export function distance(a, b) {
  return Math.hypot(a.x - b.x, a.z - b.z);
}

export function applyImpulse(agent, action, energyLimited = false) {
  if (!Number.isInteger(action) || action < 0 || action >= ACTIONS.length) throw new Error("Ação inválida.");
  if (action === 0) return false;
  if (energyLimited && agent.energy <= 0) return false;
  const [dx, dz] = ACTIONS[action];
  agent.vx += dx * 0.034;
  agent.vz += dz * 0.034;
  if (energyLimited) agent.energy = Math.max(0, agent.energy - 1);
  const speed = Math.hypot(agent.vx, agent.vz);
  const maxSpeed = 0.31;
  if (speed > maxSpeed) {
    agent.vx = (agent.vx / speed) * maxSpeed;
    agent.vz = (agent.vz / speed) * maxSpeed;
  }
  return true;
}

function moveAgent(agent) {
  agent.vx *= 0.985;
  agent.vz *= 0.985;
  agent.x += agent.vx;
  agent.z += agent.vz;
  const bound = WORLD_LIMIT - 0.8;
  if (agent.x < -bound || agent.x > bound) {
    agent.x = Math.max(-bound, Math.min(bound, agent.x));
    agent.vx *= -0.72;
  }
  if (agent.z < -bound || agent.z > bound) {
    agent.z = Math.max(-bound, Math.min(bound, agent.z));
    agent.vz *= -0.72;
  }
}

function randomPoint(random, avoid = []) {
  for (let tries = 0; tries < 100; tries++) {
    const point = { x: random.next() * 19 - 9.5, z: random.next() * 19 - 9.5 };
    if (avoid.every((other) => distance(point, other) > 3.2)) return point;
  }
  return { x: -8, z: 8 };
}

function agentState(x, z) {
  return { x, z, vx: 0, vz: 0 };
}

export function observe(state, role = "collector") {
  const own = role === "collector" ? state.collector : state.pursuer;
  const goal = role === "collector" ? state.pickup : state.collector;
  const threat = role === "collector" ? state.pursuer : state.pickup;
  const dxGoal = goal.x - own.x;
  const dzGoal = goal.z - own.z;
  const dxThreat = threat.x - own.x;
  const dzThreat = threat.z - own.z;
  const goalDistance = Math.hypot(dxGoal, dzGoal);
  const threatDistance = Math.hypot(dxThreat, dzThreat);
  const speed = Math.hypot(own.vx, own.vz);
  const energy = role === "collector" ? state.energy / MAIN_MAX_ENERGY : 1;
  const input = new Float32Array(128);
  input[0] = own.x / WORLD_LIMIT;
  input[1] = own.z / WORLD_LIMIT;
  input[2] = own.vx / 0.31;
  input[3] = own.vz / 0.31;
  input[4] = dxGoal / (WORLD_LIMIT * 2);
  input[5] = dzGoal / (WORLD_LIMIT * 2);
  input[6] = dxThreat / (WORLD_LIMIT * 2);
  input[7] = dzThreat / (WORLD_LIMIT * 2);
  input[8] = energy;
  input[9] = speed / 0.31;
  input[10] = Math.min(1, goalDistance / (WORLD_LIMIT * 2));
  input[11] = Math.min(1, threatDistance / (WORLD_LIMIT * 2));
  const goalLength = Math.max(0.0001, goalDistance);
  const threatLength = Math.max(0.0001, threatDistance);
  for (let i = 0; i < 16; i++) {
    const angle = (i / 16) * Math.PI * 2;
    const rx = Math.cos(angle);
    const rz = Math.sin(angle);
    const index = 12 + i * 6;
    const goalDot = (dxGoal / goalLength) * rx + (dzGoal / goalLength) * rz;
    const threatDot = (dxThreat / threatLength) * rx + (dzThreat / threatLength) * rz;
    const wallX = rx > 0 ? (WORLD_LIMIT - own.x) / rx : rx < 0 ? (-WORLD_LIMIT - own.x) / rx : Infinity;
    const wallZ = rz > 0 ? (WORLD_LIMIT - own.z) / rz : rz < 0 ? (-WORLD_LIMIT - own.z) / rz : Infinity;
    const wallDistance = Math.min(wallX > 0 ? wallX : Infinity, wallZ > 0 ? wallZ : Infinity, WORLD_LIMIT * 2);
    input[index] = Math.max(0, goalDot);
    input[index + 1] = Math.max(0, threatDot);
    input[index + 2] = Math.max(0, goalDot) * (1 - Math.min(1, goalDistance / 18));
    input[index + 3] = Math.max(0, threatDot) * (1 - Math.min(1, threatDistance / 18));
    input[index + 4] = Math.min(1, wallDistance / 12);
    input[index + 5] = (own.vx * rx + own.vz * rz) / 0.31;
  }
  for (let i = 0; i < 10; i++) {
    const frequency = 1 << i;
    input[108 + i * 2] = Math.sin(own.x * frequency * 0.08);
    input[109 + i * 2] = Math.cos(own.z * frequency * 0.08);
  }
  return input;
}

export class EnergyAgentSimulation {
  constructor(seed = 20261210) {
    this.random = new RandomSource(seed);
    this.collectorBrain = new DQNAgent({ inputSize: 128, hiddenSize: 256, actionCount: 9, seed: seed + 11 });
    this.pursuerBrain = new DQNAgent({ inputSize: 128, hiddenSize: 64, actionCount: 9, seed: seed + 29 });
    this.totalSteps = 0;
    this.episode = 1;
    this.totalCollected = 0;
    this.totalCaptures = 0;
    this.bestScore = 0;
    this.lastOutcome = "Aguardando início";
    this.resetEpisode();
  }

  resetEpisode() {
    const collector = agentState(-7 + this.random.next() * 2, -7 + this.random.next() * 2);
    const pursuer = agentState(7 - this.random.next() * 2, 7 - this.random.next() * 2);
    const pickup = randomPoint(this.random, [collector, pursuer]);
    this.state = {
      collector,
      pursuer,
      pickup,
      energy: MAIN_MAX_ENERGY,
      score: 0,
      steps: 0,
      stalledSteps: 0,
      previousCollectorDistance: distance(collector, pickup),
      previousPursuerDistance: distance(pursuer, collector),
      done: false
    };
  }

  step({ explore = true, train = true } = {}) {
    if (this.state.done) this.resetEpisode();
    const state = this.state;
    const beforeCollector = observe(state, "collector");
    const beforePursuer = observe(state, "pursuer");
    const collectorAction = this.collectorBrain.chooseAction(beforeCollector, explore);
    const pursuerAction = this.pursuerBrain.chooseAction(beforePursuer, explore);
    applyImpulse(state.collector, collectorAction, true);
    applyImpulse(state.pursuer, pursuerAction, false);
    moveAgent(state.collector);
    moveAgent(state.pursuer);
    state.steps++;
    this.totalSteps++;

    const newCollectorDistance = distance(state.collector, state.pickup);
    const newPursuerDistance = distance(state.pursuer, state.collector);
    let collectorReward = -0.012;
    let pursuerReward = -0.01;
    collectorReward += Math.max(-0.08, Math.min(0.08, (state.previousCollectorDistance - newCollectorDistance) * 0.035));
    pursuerReward += Math.max(-0.1, Math.min(0.1, (state.previousPursuerDistance - newPursuerDistance) * 0.05));
    if (collectorAction !== 0 && state.energy < MAIN_MAX_ENERGY) collectorReward -= 0.004;
    state.previousPursuerDistance = newPursuerDistance;

    let collected = false;
    if (newCollectorDistance < 0.9) {
      state.score++;
      this.totalCollected++;
      state.energy = Math.min(MAIN_MAX_ENERGY, state.energy + 50);
      collectorReward += 12;
      pursuerReward -= 2;
      state.pickup = randomPoint(this.random, [state.collector, state.pursuer]);
      state.previousCollectorDistance = distance(state.collector, state.pickup);
      collected = true;
    } else {
      state.previousCollectorDistance = newCollectorDistance;
    }

    const captured = newPursuerDistance < 0.92;
    if (captured) {
      collectorReward -= 24;
      pursuerReward += 24;
      this.totalCaptures++;
      this.bestScore = Math.max(this.bestScore, state.score);
      this.lastOutcome = `Interceptada após ${state.score} quadrado(s)`;
      state.done = true;
    }

    if (!captured) {
      const speed = Math.hypot(state.collector.vx, state.collector.vz);
      state.stalledSteps = state.energy === 0 && speed < 0.012 ? state.stalledSteps + 1 : 0;
      if (state.stalledSteps > 75) {
        collectorReward -= 8;
        this.bestScore = Math.max(this.bestScore, state.score);
        this.lastOutcome = `Energia esgotada com ${state.score} quadrado(s)`;
        state.done = true;
      }
      if (state.steps >= 1800 && !state.done) {
        collectorReward += 4;
        pursuerReward -= 4;
        this.bestScore = Math.max(this.bestScore, state.score);
        this.lastOutcome = `Sobreviveu ao limite com ${state.score} quadrado(s)`;
        state.done = true;
      }
    }

    const afterCollector = observe(state, "collector");
    const afterPursuer = observe(state, "pursuer");
    this.collectorBrain.remember({ state: beforeCollector, action: collectorAction, reward: collectorReward, nextState: afterCollector, done: state.done });
    this.pursuerBrain.remember({ state: beforePursuer, action: pursuerAction, reward: pursuerReward, nextState: afterPursuer, done: state.done });
    if (train && this.totalSteps % 6 === 0) {
      this.collectorBrain.train(8);
      this.pursuerBrain.train(8);
    }
    if (state.done) {
      this.bestScore = Math.max(this.bestScore, state.score);
      this.episode++;
    }
    return { collected, captured, state, collectorReward, pursuerReward };
  }

  getStats() {
    return {
      episode: this.episode,
      totalSteps: this.totalSteps,
      totalCollected: this.totalCollected,
      totalCaptures: this.totalCaptures,
      bestScore: this.bestScore,
      score: this.state.score,
      energy: this.state.energy,
      epsilonCollector: this.collectorBrain.epsilon,
      epsilonPursuer: this.pursuerBrain.epsilon,
      lossCollector: this.collectorBrain.lastLoss,
      lossPursuer: this.pursuerBrain.lastLoss,
      collectorParameters: this.collectorBrain.online.parameterCount,
      pursuerParameters: this.pursuerBrain.online.parameterCount,
      lastOutcome: this.lastOutcome
    };
  }
}
