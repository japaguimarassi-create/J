const OWNER = "japaguimarassi-create";
const REPO = "J";
const WORKFLOW = "pyrunner-python.yml";
const ORIGIN = "https://pyrunner-lab.vercel.app";

function send(res, status, data) {
  res.statusCode = status;
  res.setHeader("Content-Type", "application/json; charset=utf-8");
  res.setHeader("Cache-Control", "no-store");
  res.end(JSON.stringify(data));
}

function authorized(req) {
  const expected = process.env.PYRUNNER_ACCESS_KEY || "";
  const header = req.headers.authorization || "";
  const supplied = header.startsWith("Bearer ") ? header.slice(7) : "";
  if (!expected || !supplied || supplied.length !== expected.length) return false;
  let diff = 0;
  for (let i = 0; i < expected.length; i++) diff |= expected.charCodeAt(i) ^ supplied.charCodeAt(i);
  return diff === 0;
}

module.exports = async function handler(req, res) {
  if (req.method !== "POST") return send(res, 405, { error: "Method not allowed." });
  if (!authorized(req)) return send(res, 401, { error: "Chave de acesso inválida." });
  const origin = req.headers.origin;
  if (origin && ![ORIGIN, "https://pyrunner-lab-japaguimarassi-9526.vercel.app"].includes(origin)) {
    return send(res, 403, { error: "Origem não autorizada." });
  }
  const token = process.env.GITHUB_TOKEN;
  if (!token) return send(res, 503, { error: "GITHUB_TOKEN ainda não foi configurado nas variáveis da Vercel." });
  let body = req.body;
  if (typeof body === "string") {
    try { body = JSON.parse(body); } catch { return send(res, 400, { error: "JSON inválido." }); }
  }
  body = body || {};
  const code = typeof body.code === "string" ? body.code : "";
  const requirements = typeof body.requirements === "string" ? body.requirements : "";
  const version = ["3.10", "3.11", "3.12", "3.13"].includes(body.python_version) ? body.python_version : "3.12";
  if (!code.trim()) return send(res, 400, { error: "O código Python está vazio." });
  if (Buffer.byteLength(code, "utf8") > 48000) return send(res, 413, { error: "O código excede 48 KB." });
  if (Buffer.byteLength(requirements, "utf8") > 3000) return send(res, 413, { error: "A lista de pacotes excede 3 KB." });
  const packages = requirements.split(/\r?\n/).map(x => x.trim()).filter(x => x && !x.startsWith("#"));
  if (packages.length > 30) return send(res, 400, { error: "Máximo de 30 pacotes." });
  if (packages.some(x => !/^[A-Za-z0-9_.-]+([<>=!~].*)?$/.test(x))) return send(res, 400, { error: "Formato de pacote inválido." });
  const requestId = "r" + Date.now().toString(36) + Math.random().toString(36).slice(2, 9);
  const url = "https://api.github.com/repos/" + OWNER + "/" + REPO + "/actions/workflows/" + WORKFLOW + "/dispatches";
  const response = await fetch(url, {
    method: "POST",
    headers: {
      "Accept": "application/vnd.github+json",
      "Authorization": "Bearer " + token,
      "X-GitHub-Api-Version": "2022-11-28",
      "Content-Type": "application/json"
    },
    body: JSON.stringify({ ref: "main", inputs: { request_id: requestId, code, requirements, python_version: version } })
  });
  if (!response.ok) {
    const detail = await response.text();
    return send(res, 502, { error: "GitHub recusou a execução (" + response.status + "): " + detail.slice(0, 500) });
  }
  return send(res, 202, { request_id: requestId, status: "queued" });
};