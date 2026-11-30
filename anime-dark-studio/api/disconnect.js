export default function handler(req, res) {
  if (req.method !== "POST") return res.status(405).json({ error: "Método não permitido." });
  res.setHeader("Set-Cookie", "runway_session=; Path=/api; HttpOnly; Secure; SameSite=Strict; Max-Age=0");
  return res.status(200).json({ connected: false });
}
