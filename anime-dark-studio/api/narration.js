const versionHeader = "2024-11-06";

function readSessionKey(req) {
  const cookie = req.headers.cookie || "";
  const match = cookie.match(/(?:^|;\s*)runway_session=([^;]+)/);
  return match ? decodeURIComponent(match[1]) : "";
}

export default async function handler(req, res) {
  if (req.method !== "POST") return res.status(405).json({ error: "Método não permitido." });
  const key = readSessionKey(req);
  if (!key) return res.status(401).json({ error: "Conecte o Runway antes de gerar a narração." });
  const body = req.body || {};
  const text = typeof body.text === "string" ? body.text.trim() : "";
  if (text.length < 2 || text.length > 2000) return res.status(400).json({ error: "A narração precisa ter entre 2 e 2.000 caracteres." });
  try {
    const response = await fetch("https://api.dev.runwayml.com/v1/text_to_speech", {
      method: "POST",
      headers: { Authorization: `Bearer ${key}`, "Content-Type": "application/json", "X-Runway-Version": versionHeader },
      body: JSON.stringify({ model: "eleven_multilingual_v2", promptText: text, voice: { type: "runway-preset", presetId: "Frank" }, languageCode: "pt", outputFormat: "mp3" })
    });
    const data = await response.json().catch(() => ({}));
    if (!response.ok) {
      const upstream = data.error || data.message || data.detail;
      if (response.status === 401 || response.status === 403) return res.status(401).json({ error: "A chave Runway não tem permissão para gerar fala." });
      if (response.status === 429) return res.status(429).json({ error: "Limite de narração atingido. Tente novamente mais tarde." });
      return res.status(response.status >= 500 ? 502 : 400).json({ error: typeof upstream === "string" ? upstream.slice(0, 300) : "O Runway não conseguiu gerar essa narração." });
    }
    const taskId = data.id || data.taskId || data.task_id;
    if (!taskId || typeof taskId !== "string") return res.status(502).json({ error: "O Runway não retornou um identificador para a narração." });
    res.setHeader("Cache-Control", "no-store");
    return res.status(202).json({ taskId, status: "PENDING", kind: "audio" });
  } catch {
    return res.status(502).json({ error: "Falha ao comunicar com o serviço de narração." });
  }
}
