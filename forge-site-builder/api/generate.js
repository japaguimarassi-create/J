const GEMINI_API = "https://generativelanguage.googleapis.com/v1beta/models/";
const ALLOWED_MODELS = new Set(["gemini-3.8-flash", "gemini-3.6-flash"]);
const MAX_PROMPT_CHARS = 240000;

module.exports = async function handler(req, res) {
  res.setHeader("Cache-Control", "no-store");
  if (req.method !== "POST") return res.status(405).json({ error: "Método não permitido." });
  const apiKey = process.env.GEMINI_API_KEY || req.headers["x-gemini-key"];
  if (typeof apiKey !== "string" || apiKey.length < 12 || apiKey.length > 500) {
    return res.status(401).json({ error: "Configure GEMINI_API_KEY nas variáveis do Vercel ou informe uma chave temporária em Conexões." });
  }
  const body = req.body || {};
  const model = String(body.model || "gemini-3.8-flash");
  const prompt = body.prompt;
  if (!ALLOWED_MODELS.has(model)) return res.status(400).json({ error: "Modelo Gemini não permitido." });
  if (typeof prompt !== "string" || !prompt.trim() || prompt.length > MAX_PROMPT_CHARS) {
    return res.status(400).json({ error: "Prompt vazio ou acima do limite de contexto do FORGE." });
  }
  try {
    const response = await fetch(GEMINI_API + model + ":generateContent", {
      method: "POST",
      headers: { "Content-Type": "application/json", "x-goog-api-key": apiKey },
      body: JSON.stringify({
        contents: [{ role: "user", parts: [{ text: prompt }] }],
        generationConfig: { maxOutputTokens: 16384, responseMimeType: "application/json" }
      })
    });
    const data = await response.json();
    if (!response.ok) {
      const message = data.error?.message || "O Gemini recusou a solicitação.";
      return res.status(response.status >= 500 ? 502 : response.status).json({ error: message.slice(0, 700) });
    }
    const text = data.candidates?.[0]?.content?.parts?.map((part) => part.text || "").join("") || "";
    if (!text) return res.status(502).json({ error: "O Gemini não retornou arquivos. Tente reduzir o tamanho das referências." });
    return res.status(200).json({ text, model });
  } catch {
    return res.status(502).json({ error: "Falha ao conectar ao Gemini. Tente novamente." });
  }
};