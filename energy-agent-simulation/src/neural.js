export class RandomSource {
  constructor(seed = 1) {
    this.state = seed >>> 0 || 1;
  }

  next() {
    this.state ^= this.state << 13;
    this.state ^= this.state >>> 17;
    this.state ^= this.state << 5;
    return (this.state >>> 0) / 4294967296;
  }

  int(max) {
    return Math.floor(this.next() * max);
  }
}

export class DenseQNetwork {
  constructor(inputSize = 128, hiddenSize = 256, actionCount = 9, seed = 1) {
    if (![inputSize, hiddenSize, actionCount].every(Number.isInteger) || inputSize < 1 || hiddenSize < 1 || actionCount < 2) {
      throw new Error("Dimensões inválidas para a rede neural.");
    }
    this.inputSize = inputSize;
    this.hiddenSize = hiddenSize;
    this.actionCount = actionCount;
    this.random = new RandomSource(seed);
    this.w1 = new Float32Array(inputSize * hiddenSize);
    this.b1 = new Float32Array(hiddenSize);
    this.w2 = new Float32Array(hiddenSize * actionCount);
    this.b2 = new Float32Array(actionCount);
    this.initialize(this.w1, inputSize, hiddenSize);
    this.initialize(this.w2, hiddenSize, actionCount);
  }

  initialize(weights, fanIn, fanOut) {
    const limit = Math.sqrt(6 / (fanIn + fanOut));
    for (let i = 0; i < weights.length; i++) {
      weights[i] = (this.random.next() * 2 - 1) * limit;
    }
  }

  forward(input) {
    if (!input || input.length !== this.inputSize) {
      throw new Error(`A entrada precisa conter ${this.inputSize} valores.`);
    }
    const hidden = new Float32Array(this.hiddenSize);
    for (let h = 0; h < this.hiddenSize; h++) {
      let sum = this.b1[h];
      const offset = h * this.inputSize;
      for (let i = 0; i < this.inputSize; i++) sum += this.w1[offset + i] * input[i];
      hidden[h] = Math.tanh(sum);
    }
    const output = new Float32Array(this.actionCount);
    for (let a = 0; a < this.actionCount; a++) {
      let sum = this.b2[a];
      const offset = a * this.hiddenSize;
      for (let h = 0; h < this.hiddenSize; h++) sum += this.w2[offset + h] * hidden[h];
      output[a] = sum;
    }
    return { output, hidden };
  }

  predict(input) {
    return this.forward(input).output;
  }

  trainOne(input, action, target, learningRate = 0.001) {
    if (action < 0 || action >= this.actionCount) throw new Error("Ação fora do intervalo.");
    const { output, hidden } = this.forward(input);
    const error = output[action] - target;
    const clipped = Math.max(-1, Math.min(1, error));
    const outputGradient = clipped;
    const hiddenGradient = new Float32Array(this.hiddenSize);
    const actionOffset = action * this.hiddenSize;
    for (let h = 0; h < this.hiddenSize; h++) {
      hiddenGradient[h] = outputGradient * this.w2[actionOffset + h] * (1 - hidden[h] * hidden[h]);
    }
    const rate = Math.max(0.00001, Math.min(0.02, learningRate));
    for (let h = 0; h < this.hiddenSize; h++) {
      this.w2[actionOffset + h] -= rate * outputGradient * hidden[h];
    }
    this.b2[action] -= rate * outputGradient;
    for (let h = 0; h < this.hiddenSize; h++) {
      const offset = h * this.inputSize;
      const gradient = hiddenGradient[h];
      for (let i = 0; i < this.inputSize; i++) {
        this.w1[offset + i] -= rate * gradient * input[i];
      }
      this.b1[h] -= rate * gradient;
    }
    return error * error;
  }

  copyFrom(other) {
    if (this.inputSize !== other.inputSize || this.hiddenSize !== other.hiddenSize || this.actionCount !== other.actionCount) {
      throw new Error("Não é possível copiar redes com dimensões diferentes.");
    }
    this.w1.set(other.w1);
    this.b1.set(other.b1);
    this.w2.set(other.w2);
    this.b2.set(other.b2);
  }

  clone(seed = 1) {
    const copy = new DenseQNetwork(this.inputSize, this.hiddenSize, this.actionCount, seed);
    copy.copyFrom(this);
    return copy;
  }

  get parameterCount() {
    return this.w1.length + this.b1.length + this.w2.length + this.b2.length;
  }
}

export class ReplayBuffer {
  constructor(capacity = 6000, random = new RandomSource(99)) {
    this.capacity = capacity;
    this.random = random;
    this.entries = new Array(capacity);
    this.length = 0;
    this.cursor = 0;
  }

  push(experience) {
    this.entries[this.cursor] = {
      state: Float32Array.from(experience.state),
      action: experience.action,
      reward: experience.reward,
      nextState: Float32Array.from(experience.nextState),
      done: Boolean(experience.done)
    };
    this.cursor = (this.cursor + 1) % this.capacity;
    this.length = Math.min(this.capacity, this.length + 1);
  }

  sample(batchSize) {
    if (this.length < batchSize) return [];
    const batch = [];
    for (let i = 0; i < batchSize; i++) batch.push(this.entries[this.random.int(this.length)]);
    return batch;
  }
}

export class DQNAgent {
  constructor({ inputSize = 128, hiddenSize = 256, actionCount = 9, seed = 1, replayCapacity = 6000 } = {}) {
    this.online = new DenseQNetwork(inputSize, hiddenSize, actionCount, seed);
    this.target = this.online.clone(seed + 1);
    this.random = new RandomSource(seed + 2);
    this.memory = new ReplayBuffer(replayCapacity, new RandomSource(seed + 3));
    this.actionCount = actionCount;
    this.steps = 0;
    this.trainingSteps = 0;
    this.epsilon = 1;
    this.epsilonMin = 0.08;
    this.epsilonDecay = 0.99935;
    this.gamma = 0.97;
    this.learningRate = 0.001;
    this.lastLoss = 0;
    this.lossSamples = 0;
  }

  chooseAction(state, explore = true) {
    if (explore && this.random.next() < this.epsilon) return this.random.int(this.actionCount);
    const q = this.online.predict(state);
    let best = 0;
    for (let i = 1; i < q.length; i++) if (q[i] > q[best]) best = i;
    return best;
  }

  remember(experience) {
    this.memory.push(experience);
    this.steps++;
    this.epsilon = Math.max(this.epsilonMin, this.epsilon * this.epsilonDecay);
  }

  train(batchSize = 32) {
    const batch = this.memory.sample(batchSize);
    if (!batch.length) return this.lastLoss;
    let sumLoss = 0;
    for (const item of batch) {
      let target = item.reward;
      if (!item.done) {
        const nextValues = this.target.predict(item.nextState);
        let bestNext = -Infinity;
        for (const value of nextValues) bestNext = Math.max(bestNext, value);
        target += this.gamma * bestNext;
      }
      sumLoss += this.online.trainOne(item.state, item.action, target, this.learningRate);
    }
    this.trainingSteps++;
    this.lastLoss = sumLoss / batch.length;
    this.lossSamples++;
    if (this.trainingSteps % 120 === 0) this.target.copyFrom(this.online);
    return this.lastLoss;
  }
}
