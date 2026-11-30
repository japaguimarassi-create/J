export default async function handler(req, res) {
  if (req.method !== "POST") return res.status(405).json({ error: "Método não permitido." });
  const key = req.headers["x-runway-key"];
  if (!key || typeof key !== "string" || key.length > 512) return res.status(400).json({ error: "Chave de API inválida." });
  try {
    const response = await fetch("https://api.dev.runwayml.com/v1/tasks/00000000-0000-4000-8000-000000000000", {
      headers: { Authorization: `Bearer ${key}`, "X-Runway-Version": "2024-11-06" }
    });
    if (response.status === 401 || response.status === 403) return res.status(401).json({ error: "O Runway recusou a chave. Confira se ela pertence ao Runway Dev." });
    if (response.status >= 500) return res.status(502).json({ error: "O serviço Runway está indisponível no momento." });
    res.setHeader("Set-Cookie", `runway_session=${encodeURIComponent(key)}; Path=/api; HttpOnly; Secure; SameSite=Strict`);
    return res.status(200).json({ connected: true });
  } catch {
    return res.status(502).json({ error: "Não foi possível alcançar o Runway. Verifique sua conexão." });
  }
}
