const VERCEL_API = "https://api.vercel.com";

module.exports = async function handler(req, res) {
  res.setHeader("Cache-Control", "no-store");
  if (req.method !== "GET") return res.status(405).json({ error: "Método não permitido." });
  const token = process.env.VERCEL_ACCESS_TOKEN || req.headers["x-vercel-token"];
  const id = String(req.query.id || "");
  const teamId = String(req.query.teamId || process.env.VERCEL_TEAM_ID || "");
  if (typeof token !== "string" || token.length < 12) return res.status(401).json({ error: "Conexão Vercel ausente." });
  if (!/^[A-Za-z0-9_-]{8,120}$/.test(id)) return res.status(400).json({ error: "ID de deploy inválido." });
  if (teamId && !/^team_[A-Za-z0-9]+$/.test(teamId)) return res.status(400).json({ error: "Team ID inválido." });
  try {
    const suffix = teamId ? `?teamId=${encodeURIComponent(teamId)}` : "";
    const response = await fetch(`${VERCEL_API}/v13/deployments/${encodeURIComponent(id)}${suffix}`, { headers: { Authorization: `Bearer ${token}` } });
    const data = await response.json();
    if (!response.ok) return res.status(response.status).json({ error: data.error?.message || "Não foi possível consultar o deploy." });
    return res.status(200).json({ state: data.readyState || data.status || "BUILDING", url: data.url || "", error: data.errorMessage || "" });
  } catch {
    return res.status(502).json({ error: "Falha de comunicação com a Vercel." });
  }
};