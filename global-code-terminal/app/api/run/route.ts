import { NextRequest, NextResponse } from "next/server";

export const runtime = "nodejs";
export const maxDuration = 10;
const baseUrl = (process.env.JUDGE0_API_URL || "https://ce.judge0.com").replace(/\/$/, "");
const recentRuns = new Map<string, number[]>();

export async function POST(request: NextRequest) {
  const forwarded = request.headers.get("x-forwarded-for") || "";
  const ip = forwarded.split(",")[0].trim() || "unknown";
  const now = Date.now();
  const recent = (recentRuns.get(ip) || []).filter((time) => now - time < 60000);
  if (recent.length >= 8) return NextResponse.json({ error: "Limite temporário atingido. Aguarde um minuto." }, { status: 429 });

  let body: any;
  try {
    body = await request.json();
  } catch {
    return NextResponse.json({ error: "Requisição inválida." }, { status: 400 });
  }

  const code = typeof body?.code === "string" ? body.code : "";
  const stdin = typeof body?.stdin === "string" ? body.stdin : "";
  const languageId = Number(body?.languageId);

  if (!code.trim()) return NextResponse.json({ error: "O código está vazio." }, { status: 400 });
  if (code.length > 60000) return NextResponse.json({ error: "O código ultrapassa o limite de 60 mil caracteres." }, { status: 413 });
  if (stdin.length > 10000) return NextResponse.json({ error: "A entrada padrão ultrapassa 10 mil caracteres." }, { status: 413 });
  if (!Number.isInteger(languageId) || languageId < 1) return NextResponse.json({ error: "Selecione uma linguagem válida." }, { status: 400 });

  recent.push(now);
  recentRuns.set(ip, recent);
  if (recentRuns.size > 1000) {
    for (const [key, values] of recentRuns) {
      if (!values.some((time) => now - time < 60000)) recentRuns.delete(key);
    }
  }

  try {
    const response = await fetch(baseUrl + "/submissions?base64_encoded=false&wait=false", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        ...(process.env.JUDGE0_AUTH_TOKEN ? { "X-Auth-Token": process.env.JUDGE0_AUTH_TOKEN } : {})
      },
      body: JSON.stringify({
        source_code: code,
        language_id: languageId,
        stdin,
        cpu_time_limit: 2,
        cpu_extra_time: 1,
        wall_time_limit: 5,
        memory_limit: 128000,
        stack_limit: 64000,
        max_file_size: 1024,
        number_of_runs: 1,
        enable_per_process_and_thread_time_limit: true,
        enable_per_process_and_thread_memory_limit: true,
        enable_network: false
      }),
      signal: AbortSignal.timeout(9000)
    });
    const result = await response.json().catch(() => ({}));
    if (!response.ok || !result.token) {
      const message = typeof result.error === "string" ? result.error : "O serviço recusou a execução. Tente novamente.";
      return NextResponse.json({ error: message }, { status: response.status === 429 ? 429 : 502 });
    }
    return NextResponse.json({ token: result.token });
  } catch {
    return NextResponse.json({ error: "Falha ao enviar o código ao executor." }, { status: 502 });
  }
}
