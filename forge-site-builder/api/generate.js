const API = "https://generativelanguage.googleapis.com/v1beta";
const ALLOWED_MODELS = new Set(["gemini-3.8-flash", "gemini-3.5-flash", "gemini-3.5-flash-lite"]);
const MAX_PROMPT_CHARS = 220000;

module.exports = async function handler(req, res) {
  res.setHeader("Cache-Control", "no-store");
  res.setHeader("X-Content-Type-Options", "nosniff");
  if (req.method !== "POST") {
    res.setHeader("Allow", "POST");
    return res.status(405).json({ error: "Método não permitido." });
  }
  const key = process.env.GEMINI_API_KEY || req.headers["x-gemini-key"];
  if (typeof key !== "string" || key.length < 20 || key.length > 512) {
    return res.status(400).json({ error: "Chave Gemini ausente. Informe sua chave em Conexões ou configure GEMINI_API_KEY nas variáveis do projeto Vercel." });
  }
  const body = req.body || {};
  const model = typeof body.model === "string" ? body.model : "gemini-3.8-flash";
  const prompt = typeof body.prompt === "string" ? body.prompt : "";
  if (!ALLOWED_MODELS.has(model)) return res.status(400).json({ error: "Modelo Gemini não permitido. Atualize a página e selecione um modelo disponível." });
  if (!prompt.trim()) return res.status(400).json({ error: "O pedido de criação está vazio." });
  if (prompt.length > MAX_PROMPT_CHARS) return res.status(413).json({ error: "O pedido e os arquivos de referência ultrapassam o limite de contexto do FORGE." });

  const controller = new AbortController();
  const timeout = setTimeout(() => controller.abort(), 55000);
  try {
    const response = await fetch(API + "/models/" + encodeURIComponent(model) + ":generateContent", {
      method: "POST",
      headers: { "Content-Type": "application/json", "x-goog-api-key": key },
      body: JSON.stringify({
        contents: [{ role: "user", parts: [{ text: prompt }] }],
        generationConfig: { temperature: 0.2, responseMimeType: "application/json", maxOutputTokens: 24576 }
      }),
      signal: controller.signal
    });
    const raw = await response.text();
    let data = {};
    try { data = raw ? JSON.parse(raw) : {}; } catch {}
    if (!response.ok) {
      const detail = data.error && typeof data.error.message === "string" ? data.error.message.slice(0, 700) : "";
      const status = response.status;
      const message = status === 400
        ? "A Gemini rejeitou o pedido: " + (detail || "verifique o conteúdo e o modelo selecionado.")
        : status === 401 || status === 403
          ? "A chave Gemini foi recusada ou não tem permissão para esse modelo. Confira a chave no Google AI Studio."
          : status === 404
            ? "O modelo " + model + " não está disponível para esta chave. Selecione Gemini 3.5 Flash."
            : status === 429
              ? "Limite de requisições Gemini atingido. Aguarde um pouco e tente novamente."
              : status >= 500
                ? "O serviço Gemini está temporariamente indisponível. Tente novamente."
                : "Falha na Gemini (HTTP " + status + "): " + (detail || "requisição recusada.");
      return res.status(status === 429 ? 429 : 502).json({ error: message });
    }
    const candidate = data.candidates && data.candidates[0];
    const text = candidate && candidate.content && Array.isArray(candidate.content.parts)
      ? candidate.content.parts.map(part => typeof part.text === "string" ? part.text : "").join("")
      : "";
    if (!text.trim()) {
      const reason = candidate && candidate.finishReason;
      return res.status(502).json({
        error: reason === "MAX_TOKENS"
          ? "A resposta da IA atingiu o limite de saída. Reduza o escopo do site e tente novamente."
          : "A Gemini não retornou arquivos. Tente novamente com uma descrição mais específica."
      });
    }
    return res.status(200).json({ text, model, finishReason: candidate.finishReason || "STOP" });
  } catch (error) {
    if (error && error.name === "AbortError") return res.status(504).json({ error: "A geração excedeu 55 segundos. Tente um pedido menor." });
    return res.status(502).json({ error: "Não foi possível alcançar a API Gemini. Verifique a conexão e tente novamente." });
  } finally {
    clearTimeout(timeout);
  }
};
