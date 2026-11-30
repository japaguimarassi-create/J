const VERCEL_API = "https://api.vercel.com";

module.exports = async function handler(req, res) {
  res.setHeader("Cache-Control", "no-store");
  if (req.method !== "POST") return res.status(405).json({ error: "Método não permitido." });
  const token = process.env.VERCEL_ACCESS_TOKEN || req.headers["x-vercel-token"];
  if (!token) return res.status(200).json({ connected: false, persistent: false, needsSetup: true, message: "Configure VERCEL_ACCESS_TOKEN nas variáveis de ambiente do projeto Vercel para conectar permanentemente." });
  if (typeof token !== "string" || token.length < 12 || token.length > 500) return res.status(401).json({ error: "Token Vercel inválido." });
  try {
    const response = await fetch(`${VERCEL_API}/v2/user`, { headers: { Authorization: `Bearer ${token}` } });
    const data = await response.json();
    if (!response.ok) return res.status(response.status === 401 ? 401 : 400).json({ error: data.error?.message || "A Vercel recusou o token." });
    return res.status(200).json({ connected: true, persistent: Boolean(process.env.VERCEL_ACCESS_TOKEN), user: { username: data.user?.username || data.username || "", name: data.user?.name || data.name || "" } });
  } catch {
    return res.status(502).json({ error: "Não foi possível alcançar a API da Vercel." });
  }
};