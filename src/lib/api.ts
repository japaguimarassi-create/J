import type { NeuralGraph } from "../components/NeuralScene";

import type { NeuralGraph } from "../components/NeuralScene";

export type ApiReply = {
  ready: boolean;
  message: string;
  state?: string;
  [key: string]: unknown;
};

export type NeuralGraphReply = {
  ready: boolean;
  state: string;
  message: string;
  graph: NeuralGraph | null;
};

const apiBase = (import.meta.env.VITE_API_URL ?? "").replace(/\/$/, "");

async function request<T>(path: string, body?: unknown): Promise<T> {
  const response = await fetch(apiBase + path, {
    method: body === undefined ? "GET" : "POST",
    headers: body === undefined ? undefined : { "Content-Type": "application/json" },
    body: body === undefined ? undefined : JSON.stringify(body)
  });
  if (!response.ok) throw new Error("API HTTP " + response.status);
  return response.json() as Promise<T>;
}

export async function getHealth(): Promise<Record<string, unknown>> {
  return request("/api/v1/health");
}

export async function getConnectomeGraph(): Promise<NeuralGraphReply> {
  try {
    return await request<NeuralGraphReply>("/api/v1/connectome/graph?node_limit=30000&edge_limit=60000");
  } catch {
    return {
      ready: false,
      state: "api_unavailable",
      message: "Conectoma indisponível: o servidor não está conectado.",
      graph: null
    };
  }
}

export type NeuralGraphReply = { ready: boolean; state: string; message: string; graph: NeuralGraph | null };

export async function getConnectomeGraph(): Promise<NeuralGraphReply> {
  try {
    return await request<NeuralGraphReply>("/api/v1/connectome/graph?node_limit=30000&edge_limit=60000");
  } catch {
    return { ready: false, state: "api_unavailable", message: "Conectoma indisponível: o servidor não está conectado.", graph: null };
  }
}

export async function sendChat(message: string): Promise<ApiReply> {
  try {
    return await request<ApiReply>("/api/v1/chat", { message });
  } catch {
    return {
      ready: false,
      state: "api_unavailable",
      message: "A interface está funcionando, mas o servidor de inferência ainda não está conectado. Os pesos do núcleo Flyer-AI precisam ser treinados antes de ela responder como uma IA operacional."
    };
  }
}

export async function planGame(message: string): Promise<ApiReply> {
  try {
    return await request<ApiReply>("/api/v1/games/plan", { message });
  } catch {
    return {
      ready: false,
      state: "api_unavailable",
      message: "O planejador de jogos ainda não está conectado ao servidor. Nenhum aplicativo será aberto nem controlado até que os adaptadores da plataforma e as permissões estejam configurados."
    };
  }
}
