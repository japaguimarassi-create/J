function readSessionKey(req) {
  const cookie = req.headers.cookie || "";
  const match = cookie.match(/(?:^|;\s*)runway_session=([^;]+)/);
  return match ? decodeURIComponent(match[1]) : "";
}

export default async function handler(req, res) {
  if (req.method !== "GET") return res.status(405).json({ error: "Método não permitido." });
  const key = readSessionKey(req);
  if (!key) return res.status(401).json({ error: "A sessão Runway expirou. Conecte sua chave novamente." });
  const taskId = typeof req.query.id === "string" ? req.query.id : "";
  if (!/^[a-zA-Z0-9_-]{8,100}$/.test(taskId)) return res.status(400).json({ error: "Identificador de tarefa inválido." });
  try {
    const response = await fetch(`https://api.dev.runwayml.com/v1/tasks/${encodeURIComponent(taskId)}`, {
      headers: { Authorization: `Bearer ${key}`, "X-Runway-Version": "2024-11-06" }
    });
    const data = await response.json().catch(() => ({}));
    if (!response.ok) return res.status(response.status === 401 ? 401 : 502).json({ error: "Não foi possível consultar a tarefa no Runway." });
    const status = String(data.status || "UNKNOWN").toUpperCase();
    const failure = data.failure || data.error || data.failureReason || null;
    res.setHeader("Cache-Control", "no-store");
    return res.status(200).json({ taskId, status, progress: typeof data.progress === "number" ? data.progress : null, failure: typeof failure === "string" ? failure.slice(0, 350) : null, outputAvailable: status === "SUCCEEDED" && Array.isArray(data.output) && data.output.length > 0 });
  } catch {
    return res.status(502).json({ error: "Falha ao consultar o status da tarefa." });
  }
}
