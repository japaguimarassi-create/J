import { EnergyAgentSimulation } from "./simulation.js";
import { SimulationScene } from "./scene.js";

const $ = (id) => document.getElementById(id);
const sceneHost = $("sceneHost");
let scene = new SimulationScene(sceneHost);
let simulation = new EnergyAgentSimulation();
let running = false;
let stepsPerFrame = 1;
let lastMetricsUpdate = 0;
let previousTime = 0;

function formatInteger(value) {
  return Math.round(value).toLocaleString("pt-BR");
}

function formatLoss(value) {
  return value > 0 ? value.toFixed(4) : "—";
}

function updateMetrics(now = performance.now()) {
  if (now - lastMetricsUpdate < 100) return;
  lastMetricsUpdate = now;
  const stats = simulation.getStats();
  $("energyValue").textContent = `${formatInteger(stats.energy)} / 250`;
  $("energyFill").style.width = `${Math.max(0, Math.min(100, stats.energy / 250 * 100))}%`;
  $("scoreValue").textContent = formatInteger(stats.score);
  $("bestValue").textContent = formatInteger(stats.bestScore);
  $("episodeValue").textContent = formatInteger(stats.episode);
  $("captureValue").textContent = formatInteger(stats.totalCaptures);
  $("stepValue").textContent = formatInteger(stats.totalSteps);
  $("collectedValue").textContent = formatInteger(stats.totalCollected);
  $("epsilonCollector").textContent = `${Math.round(stats.epsilonCollector * 100)}%`;
  $("epsilonPursuer").textContent = `${Math.round(stats.epsilonPursuer * 100)}%`;
  $("lossCollector").textContent = formatLoss(stats.lossCollector);
  $("lossPursuer").textContent = formatLoss(stats.lossPursuer);
  $("mainParameters").textContent = `${formatInteger(stats.collectorParameters)} parâmetros`;
  $("pursuerParameters").textContent = `${formatInteger(stats.pursuerParameters)} parâmetros`;
  $("outcomeText").textContent = stats.lastOutcome;
  $("trainingBadge").textContent = running ? "TREINANDO" : "PAUSADO";
  $("trainingBadge").classList.toggle("active", running);
}

function setRunning(value) {
  running = value;
  $("startButton").disabled = running;
  $("pauseButton").disabled = !running;
  $("runState").classList.toggle("active", running);
  $("runStateText").textContent = running ? "EM EXECUÇÃO" : "PAUSADO";
  updateMetrics(performance.now());
}

function frame(now) {
  if (running) {
    const count = stepsPerFrame;
    for (let i = 0; i < count; i++) {
      const result = simulation.step({ explore: true, train: true });
      if (result.state.done) break;
    }
  }
  const elapsed = previousTime ? Math.min(0.08, (now - previousTime) / 1000) : 0;
  previousTime = now;
  const simTime = now / 1000;
  scene.update(simulation.state, simTime + elapsed * 0.1);
  updateMetrics(now);
  requestAnimationFrame(frame);
}

$("startButton").addEventListener("click", () => setRunning(true));
$("pauseButton").addEventListener("click", () => setRunning(false));
$("resetButton").addEventListener("click", () => {
  setRunning(false);
  scene.dispose();
  simulation = new EnergyAgentSimulation(Date.now() >>> 0);
  scene = new SimulationScene(sceneHost);
  updateMetrics(performance.now());
});
$("speedInput").addEventListener("input", (event) => {
  stepsPerFrame = Number(event.target.value);
  $("speedValue").textContent = `${stepsPerFrame}×`;
});

updateMetrics(performance.now());
requestAnimationFrame(frame);
