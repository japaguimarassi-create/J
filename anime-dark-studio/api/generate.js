const versionHeader = "2024-11-06";
const allowedDurations = [5, 10, 15];
const allowedRatios = ["720:1280", "1280:720", "960:960"];

function setSessionCookie(res, key) {
  res.setHeader("Set-Cookie", `runway_session=${encodeURIComponent(key)}; Path=/api; HttpOnly; Secure; SameSite=Strict`);
}

export default async function handler(req, res) {
  if (req.method !== "POST") return res.status(405).json({ error: "Método não permitido." });
  const suppliedKey = req.headers["x-runway-key"];
  const cookie = req.headers.cookie || "";
  const match = cookie.match(/(?:^|;\s*)runway_session=([^;]+)/);
  const key = typeof suppliedKey === "string" && suppliedKey.length > 0 ? suppliedKey.trim() : (match ? decodeURIComponent(match[1]) : "");
  if (!key || key.length > 512) return res.status(401).json({ error: "Conecte uma chave de API Runway antes de gerar." });
  const body = req.body || {};
  const prompt = typeof body.prompt === "string" ? body.prompt.trim() : "";
  const duration = Number(body.duration);
  const ratio = body.ratio;
  const audio = body.audio !== false;
  if (prompt.length < 8 || prompt.length > 1600) return res.status(400).json({ error: "O prompt precisa ter entre 8 e 1.600 caracteres." });
  if (!allowedDurations.includes(duration)) return res.status(400).json({ error: "Duração inválida. Escolha 5, 10 ou 15 segundos." });
  if (!allowedRatios.includes(ratio)) return res.status(400).json({ error: "Formato de vídeo inválido." });
  const enrichedPrompt = `Create a dark anime narrative based on this concept. Build exactly five connected cinematic shots with a clear opening, escalating tension, and a memorable final reveal. Visual direction: original high-quality 2D anime cinematography, expressive character acting, dramatic chiaroscuro, deep shadows, atmospheric haze, restrained crimson highlights, detailed hand-drawn linework, dynamic but readable camera movement, consistent character design and environment across all shots, rich composition, polished film-like motion. Respect the anime and characters named in the concept, but do not recreate an existing episode frame-for-frame or use existing logos or soundtrack. No captions, no title cards, no subtitles, no watermarks, no random written text. Concept: ${prompt}`;
  if (enrichedPrompt.length > 2500) return res.status(400).json({ error: "O prompt ficou longo demais após a direção visual. Reduza a descrição." });
  try {
    const response = await fetch("https://api.dev.runwayml.com/v1/recipes/multi_shot_video", {
      method: "POST",
      headers: { Authorization: `Bearer ${key}`, "Content-Type": "application/json", "X-Runway-Version": versionHeader },
      body: JSON.stringify({ version: "2026-06", mode: "auto", prompt: enrichedPrompt, duration, ratio, audio })
    });
    const data = await response.json().catch(() => ({}));
    if (!response.ok) {
      const upstream = data.error || data.message || data.detail;
      if (response.status === 401 || response.status === 403) return res.status(401).json({ error: "Chave Runway inválida ou sem permissão para essa geração." });
      if (response.status === 429) return res.status(429).json({ error: "Limite de solicitações atingido. Aguarde e tente novamente." });
      return res.status(response.status >= 500 ? 502 : 400).json({ error: typeof upstream === "string" ? upstream.slice(0, 350) : "O Runway recusou este prompt. Tente reformular." });
    }
    const taskId = data.id || data.taskId || data.task_id;
    if (!taskId || typeof taskId !== "string") return res.status(502).json({ error: "O Runway aceitou a solicitação, mas não retornou um identificador de tarefa válido." });
    setSessionCookie(res, key);
    res.setHeader("Cache-Control", "no-store");
    return res.status(202).json({ taskId, status: "PENDING", duration, ratio });
  } catch {
    return res.status(502).json({ error: "Falha ao comunicar com o Runway. Tente novamente." });
  }
}
