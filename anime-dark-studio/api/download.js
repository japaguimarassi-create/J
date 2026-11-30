export const config = { runtime: "edge" };

function readSessionKey(request) {
  const cookie = request.headers.get("cookie") || "";
  const match = cookie.match(/(?:^|;\s*)runway_session=([^;]+)/);
  if (!match) return "";
  try { return decodeURIComponent(match[1]); } catch { return ""; }
}

function json(body, status) {
  return new Response(JSON.stringify(body), { status, headers: { "Content-Type": "application/json; charset=utf-8", "Cache-Control": "no-store" } });
}

export default async function handler(request) {
  if (request.method !== "GET" && request.method !== "HEAD") return json({ error: "Método não permitido." }, 405);
  const key = readSessionKey(request);
  if (!key) return json({ error: "A sessão Runway expirou. Conecte sua chave novamente." }, 401);
  const url = new URL(request.url);
  const taskId = url.searchParams.get("id") || "";
  const kind = url.searchParams.get("kind") === "audio" ? "audio" : "video";
  const download = url.searchParams.get("download") === "1";
  if (!/^[a-zA-Z0-9_-]{8,100}$/.test(taskId)) return json({ error: "Identificador de tarefa inválido." }, 400);
  try {
    const taskResponse = await fetch(`https://api.dev.runwayml.com/v1/tasks/${encodeURIComponent(taskId)}`, {
      headers: { Authorization: `Bearer ${key}`, "X-Runway-Version": "2024-11-06" }
    });
    if (!taskResponse.ok) return json({ error: "Não foi possível localizar a geração." }, 502);
    const task = await taskResponse.json();
    if (String(task.status || "").toUpperCase() !== "SUCCEEDED" || !Array.isArray(task.output)) return json({ error: "A geração ainda não está pronta." }, 409);
    const mediaUrl = task.output.find((value) => typeof value === "string" && value.startsWith("https://"));
    if (!mediaUrl) return json({ error: "O provedor não retornou um arquivo de mídia válido." }, 502);
    const range = request.headers.get("range");
    const mediaResponse = await fetch(mediaUrl, { headers: range ? { Range: range } : {} });
    if (!mediaResponse.ok && mediaResponse.status !== 206) return json({ error: "Não foi possível carregar o arquivo gerado." }, 502);
    const contentType = kind === "audio" ? "audio/mpeg" : "video/mp4";
    const filename = kind === "audio" ? "anime-dark-narracao.mp3" : "anime-dark-studio.mp4";
    const headers = new Headers({
      "Content-Type": mediaResponse.headers.get("content-type") || contentType,
      "Content-Disposition": `${download ? "attachment" : "inline"}; filename="${filename}"`,
      "Cache-Control": "private, no-store",
      "Accept-Ranges": mediaResponse.headers.get("accept-ranges") || "bytes",
      "X-Content-Type-Options": "nosniff"
    });
    for (const name of ["content-length", "content-range"]) {
      const value = mediaResponse.headers.get(name);
      if (value) headers.set(name, value);
    }
    return new Response(request.method === "HEAD" ? null : mediaResponse.body, { status: mediaResponse.status, headers });
  } catch {
    return json({ error: "Erro ao transmitir o arquivo. Gere novamente ou tente baixar mais tarde." }, 502);
  }
}
