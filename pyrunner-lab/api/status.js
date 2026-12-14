const OWNER = "japaguimarassi-create";
const REPO = "J";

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

async function github(path, token) {
  const response = await fetch("https://api.github.com" + path, {
    headers: { "Accept": "application/vnd.github+json", "Authorization": "Bearer " + token, "X-GitHub-Api-Version": "2022-11-28" }
  });
  if (!response.ok) throw new Error("GitHub API " + response.status);
  return response.json();
}

async function unzipText(buffer, wanted) {
  const bytes = new Uint8Array(buffer);
  const view = new DataView(buffer);
  let eocd = -1;
  for (let i = bytes.length - 22; i >= Math.max(0, bytes.length - 65558); i--) {
    if (view.getUint32(i, true) === 0x06054b50) { eocd = i; break; }
  }
  if (eocd < 0) return "";
  const count = view.getUint16(eocd + 10, true);
  let offset = view.getUint32(eocd + 16, true);
  for (let i = 0; i < count; i++) {
    if (view.getUint32(offset, true) !== 0x02014b50) break;
    const method = view.getUint16(offset + 10, true);
    const compressedSize = view.getUint32(offset + 20, true);
    const nameLength = view.getUint16(offset + 28, true);
    const extraLength = view.getUint16(offset + 30, true);
    const commentLength = view.getUint16(offset + 32, true);
    const localOffset = view.getUint32(offset + 42, true);
    const name = new TextDecoder().decode(bytes.slice(offset + 46, offset + 46 + nameLength));
    if (name.endsWith("/" + wanted) || name === wanted) {
      const localName = view.getUint16(localOffset + 26, true);
      const localExtra = view.getUint16(localOffset + 28, true);
      const start = localOffset + 30 + localName + localExtra;
      const compressed = bytes.slice(start, start + compressedSize);
      let result;
      if (method === 0) result = compressed;
      else if (method === 8) {
        const stream = new Blob([compressed]).stream().pipeThrough(new DecompressionStream("deflate-raw"));
        result = new Uint8Array(await new Response(stream).arrayBuffer());
      } else return "";
      return new TextDecoder().decode(result);
    }
    offset += 46 + nameLength + extraLength + commentLength;
  }
  return "";
}

module.exports = async function handler(req, res) {
  if (req.method !== "GET") return send(res, 405, { error: "Method not allowed." });
  if (!authorized(req)) return send(res, 401, { error: "Chave de acesso inválida." });
  const token = process.env.GITHUB_TOKEN;
  if (!token) return send(res, 503, { error: "GITHUB_TOKEN ainda não foi configurado." });
  const requestId = String(req.query.request_id || "");
  if (!/^r[a-z0-9]{8,30}$/.test(requestId)) return send(res, 400, { error: "Identificador inválido." });
  try {
    const runs = await github("/repos/" + OWNER + "/" + REPO + "/actions/workflows/pyrunner-python.yml/runs?event=workflow_dispatch&per_page=20", token);
    const run = (runs.workflow_runs || []).find(item => item.name === "PyRunner-" + requestId);
    if (!run) return send(res, 200, { status: "queued" });
    const result = { status: run.status, conclusion: run.conclusion, html_url: run.html_url };
    if (run.status === "completed") {
      const artifacts = await github("/repos/" + OWNER + "/" + REPO + "/actions/runs/" + run.id + "/artifacts", token);
      const artifact = (artifacts.artifacts || []).find(item => item.name === "pyrunner-output-" + run.id && !item.expired);
      if (artifact) {
        const download = await fetch("https://api.github.com/repos/" + OWNER + "/" + REPO + "/actions/artifacts/" + artifact.id + "/zip", {
          headers: { "Accept": "application/vnd.github+json", "Authorization": "Bearer " + token, "X-GitHub-Api-Version": "2022-11-28" }
        });
        if (download.ok) {
          const zip = await download.arrayBuffer();
          result.output = await unzipText(zip, "output.txt");
          const exit = await unzipText(zip, "exit-code.txt");
          if (exit.trim()) result.exit_code = Number(exit.trim());
        }
      }
    }
    return send(res, 200, result);
  } catch (error) {
    return send(res, 502, { error: error.message || "Falha ao consultar o GitHub." });
  }
};