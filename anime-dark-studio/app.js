const $ = (id) => document.getElementById(id);
const state = { duration: 15, connected: false, busy: false, currentTask: null, history: loadHistory() };
const HISTORY_KEY = "anime-dark-studio-history-v1";

function loadHistory() {
  try {
    const value = JSON.parse(localStorage.getItem(HISTORY_KEY) || "[]");
    return Array.isArray(value) ? value.slice(0, 30) : [];
  } catch {
    return [];
  }
}

function saveHistory() {
  try { localStorage.setItem(HISTORY_KEY, JSON.stringify(state.history.slice(0, 30))); } catch {}
  renderHistory();
}

function setConnection(connected) {
  state.connected = connected;
  $("connectionDot").classList.toggle("connected", connected);
  $("connectionLabel").textContent = connected ? "Runway conectado" : "Runway desconectado";
  $("connectedActions").classList.toggle("hidden", !connected);
  $("saveKeyButton").textContent = connected ? "Atualizar chave ↗" : "Conectar ↗";
}

async function checkSession() {
  try {
    const response = await fetch("/api/session", { cache: "no-store" });
    const data = await response.json();
    setConnection(Boolean(data.connected));
  } catch {
    setConnection(false);
  }
}

function openSettings() {
  $("settingsError").textContent = "";
  $("settingsModal").classList.add("open");
  $("settingsModal").setAttribute("aria-hidden", "false");
}

function closeSettings() {
  $("settingsModal").classList.remove("open");
  $("settingsModal").setAttribute("aria-hidden", "true");
}

function showView(view) {
  const create = view === "create";
  $("createView").classList.toggle("active", create);
  $("historyView").classList.toggle("active", !create);
  document.querySelectorAll(".nav-item").forEach((button) => button.classList.toggle("active", button.dataset.view === view));
  $("crumbCurrent").textContent = create ? "Criar vídeo" : "Histórico";
  if (!create) renderHistory();
  window.scrollTo({ top: 0, behavior: "smooth" });
}

function setProgress(title, detail, percent) {
  $("generationProgress").classList.remove("hidden");
  $("progressTitle").textContent = title;
  $("progressDetail").textContent = detail;
  $("progressPercent").textContent = `${Math.max(0, Math.min(100, percent))}%`;
  $("progressBar").style.width = `${Math.max(3, Math.min(100, percent))}%`;
}

function setBusy(busy) {
  state.busy = busy;
  $("generateButton").disabled = busy;
  $("generateButton").querySelector("span:nth-child(2)").textContent = busy ? "Gerando..." : "Gerar vídeo";
}

function getErrorMessage(data, fallback) {
  const raw = data && (data.error || data.message);
  return typeof raw === "string" && raw.length < 400 ? raw : fallback;
}

async function requestJson(url, options = {}) {
  const response = await fetch(url, options);
  let data = {};
  try { data = await response.json(); } catch {}
  if (!response.ok) throw new Error(getErrorMessage(data, `Falha na solicitação (${response.status}).`));
  return data;
}

function addHistory(item) {
  state.history = [item, ...state.history.filter((entry) => entry.taskId !== item.taskId)].slice(0, 30);
  saveHistory();
}

function updateHistory(taskId, updates) {
  state.history = state.history.map((item) => item.taskId === taskId ? { ...item, ...updates } : item);
  saveHistory();
}

async function pollTask(taskId, kind, onProgress) {
  const started = Date.now();
  let lastProgress = 8;
  while (Date.now() - started < 20 * 60 * 1000) {
    const data = await requestJson(`/api/task?id=${encodeURIComponent(taskId)}`, { cache: "no-store" });
    const status = String(data.status || "").toUpperCase();
    if (["SUCCEEDED", "SUCCESS", "COMPLETED"].includes(status)) return data;
    if (["FAILED", "ERROR", "CANCELLED"].includes(status)) throw new Error(data.failure || "A geração foi recusada pelo provedor. Tente ajustar o prompt.");
    lastProgress = Math.min(93, lastProgress + 4);
    onProgress(lastProgress, kind === "video" ? "O motor está criando as cenas e conectando os cortes..." : "A voz está sendo sintetizada...");
    await new Promise((resolve) => setTimeout(resolve, 7000));
  }
  throw new Error("A geração demorou mais que o limite desta sessão. O trabalho pode continuar no Runway; consulte o histórico depois.");
}

function showVideo(taskId) {
  const source = `/api/download?id=${encodeURIComponent(taskId)}&kind=video`;
  $("outputVideo").src = source;
  $("outputVideo").load();
  $("downloadVideo").href = `${source}&download=1`;
  $("resultArea").classList.remove("hidden");
  $("previewStage").classList.add("video-ready");
  const old = $("previewStage").querySelector("video");
  if (old) old.remove();
  $("previewStage").replaceChildren();
  const preview = document.createElement("video");
  preview.controls = true;
  preview.playsInline = true;
  preview.preload = "metadata";
  preview.src = source;
  $("previewStage").appendChild(preview);
  $("previewStage").classList.add("video-ready");
}

function showNarration(taskId) {
  const source = `/api/download?id=${encodeURIComponent(taskId)}&kind=audio`;
  $("narrationAudio").src = source;
  $("narrationAudio").load();
  $("downloadNarration").href = `${source}&download=1`;
  $("narrationResult").classList.remove("hidden");
}

async function createVideo() {
  if (state.busy) return;
  const prompt = $("promptInput").value.trim();
  const apiKey = $("apiKeyInput").value.trim();
  $("formError").textContent = "";
  if (prompt.length < 8) {
    $("formError").textContent = "Descreva melhor a ideia. Use pelo menos 8 caracteres.";
    $("promptInput").focus();
    return;
  }
  if (!state.connected && !apiKey) {
    $("formError").textContent = "Conecte uma chave da API Runway para iniciar a geração.";
    openSettings();
    return;
  }
  setBusy(true);
  $("resultArea").classList.add("hidden");
  $("narrationResult").classList.add("hidden");
  $("generationProgress").classList.remove("hidden");
  $("previewStage").classList.remove("video-ready");
  $("previewStage").innerHTML = '<div class="stage-grid"></div><div class="stage-glow"></div><div class="stage-rings"><span></span><span></span><span></span></div><div class="stage-center"><div class="play-emblem"><span>◌</span></div><span class="stage-caption">GENERATING YOUR STORY</span><strong>ANIME <em>DARK</em></strong><small>5 SHOTS · CINEMATIC AI</small></div><div class="stage-corner top-left">AD / 001</div><div class="stage-corner top-right">AI</div><div class="stage-corner bottom-left">RENDERING</div><div class="stage-corner bottom-right">● REC</div>';
  setProgress("Iniciando geração", "Enviando o conceito para o motor de vídeo...", 5);
  try {
    const headers = { "Content-Type": "application/json" };
    if (apiKey) headers["x-runway-key"] = apiKey;
    const data = await requestJson("/api/generate", {
      method: "POST",
      headers,
      body: JSON.stringify({ prompt, duration: state.duration, ratio: $("ratioSelect").value, audio: $("audioToggle").checked })
    });
    setConnection(true);
    $("apiKeyInput").value = "";
    state.currentTask = data.taskId;
    const item = { taskId: data.taskId, kind: "video", prompt, duration: state.duration, ratio: $("ratioSelect").value, createdAt: new Date().toISOString(), status: "processing" };
    addHistory(item);
    setProgress("Criando cinco cenas", "A IA está construindo a sequência cinematográfica...", 12);
    await pollTask(data.taskId, "video", (percent, detail) => setProgress("Renderizando vídeo", detail, percent));
    updateHistory(data.taskId, { status: "completed" });
    showVideo(data.taskId);
    setProgress("Vídeo pronto", "Prévia carregada. Baixe o MP4 para manter uma cópia permanente.", 100);
    if ($("narrationInput").value.trim()) await createNarration($("narrationInput").value.trim(), prompt);
    $("resultArea").scrollIntoView({ behavior: "smooth", block: "nearest" });
  } catch (error) {
    $("formError").textContent = error.message || "Não foi possível concluir a geração.";
    setProgress("Geração interrompida", "Verifique sua conexão, chave e créditos do Runway.", 0);
  } finally {
    setBusy(false);
  }
}

async function createNarration(text, prompt) {
  setProgress("Gerando narração", "Criando uma faixa de voz em português...", 15);
  try {
    const data = await requestJson("/api/narration", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ text, voice: "Frank" })
    });
    addHistory({ taskId: data.taskId, kind: "audio", prompt: `Narração: ${prompt}`, createdAt: new Date().toISOString(), status: "processing" });
    await pollTask(data.taskId, "audio", (percent, detail) => setProgress("Gerando narração", detail, percent));
    updateHistory(data.taskId, { status: "completed" });
    showNarration(data.taskId);
    setProgress("Vídeo e narração prontos", "O MP3 é entregue separado para sincronização no editor.", 100);
  } catch (error) {
    $("formError").textContent = `O vídeo foi gerado, mas a narração falhou: ${error.message}`;
  }
}

async function connectKey() {
  const apiKey = $("apiKeyInput").value.trim();
  $("settingsError").textContent = "";
  if (!apiKey) {
    $("settingsError").textContent = "Cole sua chave da API Runway.";
    return;
  }
  $("saveKeyButton").disabled = true;
  $("saveKeyButton").textContent = "Validando...";
  try {
    await requestJson("/api/connect", { method: "POST", headers: { "Content-Type": "application/json", "x-runway-key": apiKey }, body: "{}" });
    $("apiKeyInput").value = "";
    setConnection(true);
    closeSettings();
  } catch (error) {
    $("settingsError").textContent = error.message;
  } finally {
    $("saveKeyButton").disabled = false;
    $("saveKeyButton").textContent = "Conectar ↗";
  }
}

async function disconnect() {
  try { await requestJson("/api/disconnect", { method: "POST" }); } catch {}
  setConnection(false);
  closeSettings();
}

function renderHistory() {
  $("historyCount").textContent = String(state.history.filter((item) => item.kind === "video").length);
  $("historyList").innerHTML = "";
  $("emptyHistory").classList.toggle("hidden", state.history.length > 0);
  state.history.forEach((item) => {
    const card = document.createElement("article");
    card.className = "history-item";
    const date = new Date(item.createdAt || Date.now()).toLocaleString("pt-BR", { day: "2-digit", month: "short", hour: "2-digit", minute: "2-digit" });
    const title = item.kind === "audio" ? "Faixa de narração" : (item.prompt || "Projeto sem título");
    const status = item.status === "completed" ? "CONCLUÍDO" : item.status === "failed" ? "FALHOU" : "EM PROCESSO";
    card.innerHTML = `<div class="history-item-head"><small>${item.kind === "audio" ? "ÁUDIO MP3" : "VÍDEO MP4"} · ${date}</small><span class="history-status">${status}</span></div><strong></strong><p></p><div class="history-actions"></div>`;
    card.querySelector("strong").textContent = title.length > 54 ? `${title.slice(0, 54)}…` : title;
    card.querySelector("p").textContent = item.kind === "audio" ? "Narração separada em português." : `${item.duration || 15}s · ${item.ratio === "720:1280" ? "9:16 vertical" : item.ratio === "1280:720" ? "16:9 horizontal" : "1:1 quadrado"}`;
    const actions = card.querySelector(".history-actions");
    if (item.kind === "video") {
      const preview = document.createElement("button");
      preview.textContent = "Abrir vídeo";
      preview.addEventListener("click", () => { showView("create"); showVideo(item.taskId); });
      actions.appendChild(preview);
    } else {
      const link = document.createElement("a");
      link.href = `/api/download?id=${encodeURIComponent(item.taskId)}&kind=audio&download=1`;
      link.textContent = "Baixar MP3";
      actions.appendChild(link);
    }
    const remove = document.createElement("button");
    remove.textContent = "Remover";
    remove.addEventListener("click", () => { state.history = state.history.filter((entry) => entry.taskId !== item.taskId); saveHistory(); });
    actions.appendChild(remove);
    $("historyList").appendChild(card);
  });
}

$("promptInput").addEventListener("input", () => { $("promptCount").textContent = `${$("promptInput").value.length} / 1600`; });
$("narrationInput").addEventListener("input", () => { $("narrationCount").textContent = `${$("narrationInput").value.length} / 2000`; });
document.querySelectorAll(".prompt-chip").forEach((button) => button.addEventListener("click", () => { $("promptInput").value = button.dataset.prompt; $("promptInput").dispatchEvent(new Event("input")); $("promptInput").focus(); }));
document.querySelectorAll("#durationOptions button").forEach((button) => button.addEventListener("click", () => { state.duration = Number(button.dataset.value); document.querySelectorAll("#durationOptions button").forEach((entry) => entry.classList.toggle("selected", entry === button)); }));
document.querySelectorAll(".nav-item").forEach((button) => button.addEventListener("click", () => showView(button.dataset.view)));
$("generateButton").addEventListener("click", createVideo);
$("openSettings").addEventListener("click", openSettings);
$("topSettings").addEventListener("click", openSettings);
$("closeSettings").addEventListener("click", closeSettings);
$("settingsModal").addEventListener("click", (event) => { if (event.target === $("settingsModal")) closeSettings(); });
$("saveKeyButton").addEventListener("click", connectKey);
$("disconnectButton").addEventListener("click", disconnect);
$("backToCreate").addEventListener("click", () => showView("create"));
$("emptyCreate").addEventListener("click", () => showView("create"));
$("newVideoButton").addEventListener("click", () => { $("promptInput").value = ""; $("promptInput").dispatchEvent(new Event("input")); $("narrationInput").value = ""; $("narrationInput").dispatchEvent(new Event("input")); $("resultArea").classList.add("hidden"); $("narrationResult").classList.add("hidden"); $("generationProgress").classList.add("hidden"); window.scrollTo({ top: 0, behavior: "smooth" }); });

renderHistory();
checkSession();
if ("serviceWorker" in navigator) window.addEventListener("load", () => navigator.serviceWorker.register("/sw.js").catch(() => {}));
