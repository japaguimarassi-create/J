const VERCEL_API = "https://api.vercel.com";
const MAX_PROJECT_BYTES = 2.5 * 1024 * 1024;
const MAX_FILES = 100;

function queryFor(teamId) {
  return teamId ? `?teamId=${encodeURIComponent(teamId)}` : "";
}
function validTeamId(value) {
  return !value || (typeof value === "string" && /^team_[A-Za-z0-9]+$/.test(value));
}
function normalizeFiles(files) {
  if (!Array.isArray(files) || files.length < 1 || files.length > MAX_FILES) throw new Error(`O projeto deve conter entre 1 e ${MAX_FILES} arquivos.`);
  let total = 0;
  const paths = new Set();
  return files.map((entry) => {
    const file = String(entry.file || "").replace(/\\/g, "/").replace(/^\/+/, "");
    const parts = file.split("/");
    if (!file || file.length > 240 || parts.some((part) => !part || part === "." || part === "..") || /[\u0000-\u001f]/.test(file)) throw new Error(`Caminho de arquivo inválido: ${file.slice(0, 80)}`);
    if (/(^|\/)(\.env(?:\..*)?|secrets?\.(?:json|ya?ml)|credentials?\.json)$/i.test(file)) throw new Error("Arquivos de credenciais não podem ser publicados.");
    if (paths.has(file)) throw new Error(`Arquivo duplicado: ${file}`);
    paths.add(file);
    if (typeof entry.data !== "string" || !["utf-8", "base64"].includes(entry.encoding || "utf-8")) throw new Error(`Conteúdo inválido: ${file}`);
    const encoding = entry.encoding || "utf-8";
    total += encoding === "base64" ? Math.floor(entry.data.length * 0.75) : Buffer.byteLength(entry.data, "utf8");
    if (total > MAX_PROJECT_BYTES) throw new Error("O projeto ultrapassa 2,5 MB.");
    return { file, data: entry.data, encoding };
  });
}
function detectFramework(files) {
  const packageFile = files.find((file) => file.file === "package.json" && file.encoding === "utf-8");
  if (!packageFile) return null;
  try {
    const pkg = JSON.parse(packageFile.data);
    const deps = { ...(pkg.dependencies || {}), ...(pkg.devDependencies || {}) };
    if (deps.next) return "nextjs";
    if (deps.astro) return "astro";
    if (deps.nuxt) return "nuxtjs";
    if (deps.sveltekit || deps["@sveltejs/kit"]) return "sveltekit";
    if (deps.vite) return "vite";
    if (deps["react-scripts"]) return "create-react-app";
    if (deps.vue) return "vue";
  } catch {}
  return null;
}
async function vercelFetch(path, token, options = {}) {
  const response = await fetch(`${VERCEL_API}${path}`, {
    ...options,
    headers: { Authorization: `Bearer ${token}`, "Content-Type": "application/json", ...(options.headers || {}) }
  });
  const text = await response.text();
  let data;
  try { data = text ? JSON.parse(text) : {}; } catch { data = { error: { message: text.slice(0, 500) } }; }
  return { response, data };
}
module.exports = async function handler(req, res) {
  res.setHeader("Cache-Control", "no-store");
  if (req.method !== "POST") return res.status(405).json({ error: "Método não permitido." });
  const token = process.env.VERCEL_ACCESS_TOKEN || req.headers["x-vercel-token"];
  if (typeof token !== "string" || token.length < 12 || token.length > 500) return res.status(401).json({ error: "Conexão persistente ausente. Configure VERCEL_ACCESS_TOKEN nas variáveis de ambiente do projeto Vercel." });
  const body = req.body || {};
  const projectName = String(body.projectName || "").toLowerCase();
  const teamId = body.teamId || process.env.VERCEL_TEAM_ID || "";
  if (!/^[a-z0-9][a-z0-9-]{0,59}$/.test(projectName)) return res.status(400).json({ error: "Nome do projeto inválido." });
  if (!validTeamId(teamId)) return res.status(400).json({ error: "Team ID inválido." });
  let files;
  try { files = normalizeFiles(body.files); }
  catch (error) { return res.status(400).json({ error: error.message }); }
  const query = queryFor(teamId);
  try {
    const auth = await vercelFetch("/v2/user", token);
    if (!auth.response.ok) return res.status(401).json({ error: "Token Vercel inválido ou sem acesso." });
    const framework = detectFramework(files);
    let project;
    let created = false;
    const existing = await vercelFetch(`/v9/projects/${encodeURIComponent(projectName)}${query}`, token);
    if (existing.response.ok) {
      project = existing.data;
    } else if (existing.response.status === 404) {
      const createdProject = await vercelFetch(`/v11/projects${query}`, token, { method: "POST", body: JSON.stringify({ name: projectName, framework }) });
      if (!createdProject.response.ok) return res.status(createdProject.response.status).json({ error: createdProject.data.error?.message || "Não foi possível criar o projeto na Vercel." });
      project = createdProject.data;
      created = true;
    } else {
      return res.status(existing.response.status).json({ error: existing.data.error?.message || "Não foi possível consultar o projeto na Vercel." });
    }
    const target = body.target === "preview" ? "preview" : "production";
    const deploymentBody = { name: projectName, project: project.id || project.projectId || projectName, files, target, cleanUrls: true, trailingSlash: false };
    if (created) deploymentBody.projectSettings = { framework, buildCommand: null, devCommand: null, installCommand: null, outputDirectory: null };
    const deployQuery = `${query ? `${query}&` : "?"}skipAutoDetectionConfirmation=1`;
    const deployed = await vercelFetch(`/v13/deployments${deployQuery}`, token, { method: "POST", body: JSON.stringify(deploymentBody) });
    if (!deployed.response.ok) return res.status(deployed.response.status).json({ error: deployed.data.error?.message || "A Vercel não conseguiu iniciar o deploy." });
    return res.status(200).json({ id: deployed.data.id || deployed.data.uid, url: deployed.data.url, state: deployed.data.readyState || deployed.data.status || "BUILDING", projectId: project.id || null, projectCreated: created, target });
  } catch {
    return res.status(502).json({ error: "Falha de comunicação com a Vercel. Tente novamente." });
  }
};