import { NextResponse } from "next/server";

export const revalidate = 3600;
const baseUrl = (process.env.JUDGE0_API_URL || "https://ce.judge0.com").replace(/\/$/, "");

export async function GET() {
  try {
    const response = await fetch(baseUrl + "/languages", {
      headers: process.env.JUDGE0_AUTH_TOKEN ? { "X-Auth-Token": process.env.JUDGE0_AUTH_TOKEN } : {},
      next: { revalidate: 3600 }
    });
    if (!response.ok) return NextResponse.json({ error: "O catálogo de linguagens não respondeu." }, { status: 503 });
    const data = await response.json();
    const languages = Array.isArray(data)
      ? data.filter((item: any) => item && Number.isInteger(item.id) && item.name && !item.is_archived)
          .map((item: any) => ({
            id: item.id,
            name: String(item.name),
            version: String(item.version || ""),
            aliases: Array.isArray(item.aliases) ? item.aliases.map(String) : []
          }))
          .sort((a: any, b: any) => a.name.localeCompare(b.name))
      : [];
    return NextResponse.json({ languages }, {
      headers: { "Cache-Control": "public, s-maxage=3600, stale-while-revalidate=86400" }
    });
  } catch {
    return NextResponse.json({ error: "Não foi possível conectar ao serviço de execução." }, { status: 503 });
  }
}
