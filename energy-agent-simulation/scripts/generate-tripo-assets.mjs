import fs from "node:fs/promises";
import path from "node:path";

const apiKey = process.env.TRIPO_API_KEY;
if (!apiKey) throw new Error("Configure TRIPO_API_KEY as a GitHub Actions secret before running this workflow.");

const endpoint = "https://openapi.tripo3d.ai/v3";
const outputDir = path.resolve("energy-agent-simulation/public/models");
const model = process.env.TRIPO_MODEL || "P1-20260311";
const faceLimit = Number(process.env.TRIPO_FACE_LIMIT || 1800);
const assets = [
  {
    filename: "collector.glb",
    prompt: "A single compact autonomous AI collector drone, perfectly spherical smooth metallic cobalt blue shell, subtle cyan luminous circular core and small precision surface panels, no arms, no legs, no wheels, no stand, centered isolated 3D game asset, clean low-poly geometry, readable silhouette, neutral studio lighting, real-time mobile asset"
  },
  {
    filename: "pursuer.glb",
    prompt: "A single compact autonomous interceptor drone, perfectly spherical dark graphite and vivid crimson red metallic shell, narrow red luminous core, subtle angular armor panels, no arms, no legs, no wheels, no stand, centered isolated 3D game asset, clean low-poly geometry, readable silhouette, neutral studio lighting, real-time mobile asset"
  },
  {
    filename: "energy-cell.glb",
    prompt: "A single floating energy pickup shaped as a perfectly cubic golden amber crystal, beveled sharp edges, small bright cyan-white core visible through translucent amber material, no base, no text, centered isolated 3D game asset, clean low-poly geometry, readable silhouette, real-time mobile asset"
  }
];

async function requestJson(url, options = {}) {
  const response = await fetch(url, {
    ...options,
    headers: {
      Authorization: `Bearer ${apiKey}`,
      "Content-Type": "application/json",
      ...(options.headers || {})
    }
  });
  const body = await response.json().catch(() => ({}));
  if (!response.ok || body.code !== 0) {
    throw new Error(`Tripo API ${response.status}: ${body.message || JSON.stringify(body)}`);
  }
  return body.data;
}

async function generate(asset) {
  process.stdout.write(`Submitting ${asset.filename}...\n`);
  const task = await requestJson(`${endpoint}/generation/text-to-model`, {
    method: "POST",
    body: JSON.stringify({
      prompt: asset.prompt,
      model,
      face_limit: faceLimit,
      texture: true,
      pbr: true,
      texture_quality: "fast",
      auto_size: false
    })
  });
  const taskId = task.task_id;
  if (!taskId) throw new Error(`Tripo não retornou task_id para ${asset.filename}.`);
  const deadline = Date.now() + 12 * 60 * 1000;
  let result;
  while (Date.now() < deadline) {
    await new Promise((resolve) => setTimeout(resolve, 2500));
    result = await requestJson(`${endpoint}/tasks/${encodeURIComponent(taskId)}`, { method: "GET", headers: { "Content-Type": "application/json" } });
    process.stdout.write(`${asset.filename}: ${result.status || "running"} ${result.progress ?? 0}%\n`);
    if (result.status === "success") break;
    if (result.status === "failed" || result.status === "cancelled") {
      throw new Error(`Tripo encerrou ${asset.filename} com status ${result.status}.`);
    }
  }
  if (result?.status !== "success" || !result.output?.model_url) {
    throw new Error(`Tempo limite atingido ao gerar ${asset.filename}. Consulte task ${taskId} no Tripo.`);
  }
  const download = await fetch(result.output.model_url);
  if (!download.ok) throw new Error(`Falha ao baixar ${asset.filename}: HTTP ${download.status}`);
  const bytes = new Uint8Array(await download.arrayBuffer());
  if (bytes.byteLength < 1000) throw new Error(`O modelo ${asset.filename} retornou um arquivo muito pequeno.`);
  await fs.writeFile(path.join(outputDir, asset.filename), bytes);
  return { file: asset.filename, taskId, bytes: bytes.byteLength, preview: result.output.rendered_image_url || null };
}

await fs.mkdir(outputDir, { recursive: true });
const results = [];
for (const asset of assets) results.push(await generate(asset));
const manifest = {
  provider: "Tripo3D",
  model_family: model,
  generated_at: new Date().toISOString(),
  status: "generated",
  assets: results
};
await fs.writeFile(path.join(outputDir, "manifest.json"), JSON.stringify(manifest, null, 2) + "\n");
process.stdout.write(JSON.stringify(manifest, null, 2) + "\n");
