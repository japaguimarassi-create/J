import { NextRequest, NextResponse } from "next/server";

export const runtime = "nodejs";
export const maxDuration = 10;
const baseUrl = (process.env.JUDGE0_API_URL || "https://ce.judge0.com").replace(/\/$/, "");

export async function GET(request: NextRequest, context: { params: Promise<{ token: string }> }) {
  const { token } = await context.params;
  if (!/^[0-9a-f-]{30,40}$/i.test(token)) {
    return NextResponse.json({ error: "Identificador de execução inválido." }, { status: 400 });
  }

  try {
    const response = await fetch(
      baseUrl + "/submissions/" + token + "?base64_encoded=false&fields=stdout,stderr,compile_output,message,status,time,memory",
      {
        headers: process.env.JUDGE0_AUTH_TOKEN ? { "X-Auth-Token": process.env.JUDGE0_AUTH_TOKEN } : {},
        cache: "no-store",
        signal: AbortSignal.timeout(8000)
      }
    );
    const data = await response.json().catch(() => ({}));
    if (!response.ok) return NextResponse.json({ error: "Não foi possível consultar o resultado." }, { status: 502 });
    const output = {
      stdout: typeof data.stdout === "string" ? data.stdout.slice(0, 16000) : "",
      stderr: typeof data.stderr === "string" ? data.stderr.slice(0, 12000) : "",
      compileOutput: typeof data.compile_output === "string" ? data.compile_output.slice(0, 12000) : "",
      message: typeof data.message === "string" ? data.message.slice(0, 4000) : "",
      status: data.status || { id: 0, description: "Desconhecido" },
      time: data.time ?? null,
      memory: data.memory ?? null
    };
    return NextResponse.json(output, { headers: { "Cache-Control": "no-store" } });
  } catch {
    return NextResponse.json({ error: "Falha ao consultar o resultado." }, { status: 502 });
  }
}
