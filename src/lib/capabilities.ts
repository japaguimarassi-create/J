export type CapabilityState = "foundation" | "planned" | "requires_adapter" | "requires_training";

export type Capability = {
  id: string;
  name: string;
  domain: string;
  state: CapabilityState;
  permission: "none" | "per_action" | "scoped";
};

export const capabilityRegistry: Capability[] = [
  { id: "conversation", name: "Conversation and reasoning", domain: "core", state: "requires_training", permission: "none" },
  { id: "programming", name: "Programming and debugging", domain: "creation", state: "planned", permission: "scoped" },
  { id: "web-research", name: "Public web research", domain: "research", state: "planned", permission: "scoped" },
  { id: "file-analysis", name: "File reading and analysis", domain: "files", state: "planned", permission: "per_action" },
  { id: "image-understanding", name: "Image understanding", domain: "vision", state: "planned", permission: "per_action" },
  { id: "audio-understanding", name: "Audio understanding", domain: "audio", state: "planned", permission: "per_action" },
  { id: "speech", name: "Speech input and output", domain: "audio", state: "planned", permission: "per_action" },
  { id: "video-understanding", name: "Video understanding", domain: "vision", state: "planned", permission: "per_action" },
  { id: "long-term-memory", name: "Long-term memory", domain: "memory", state: "planned", permission: "scoped" },
  { id: "tool-use", name: "External tool orchestration", domain: "tools", state: "planned", permission: "per_action" },
  { id: "android-control", name: "Android app control", domain: "device", state: "requires_adapter", permission: "per_action" },
  { id: "platform-search", name: "Game search inside platforms", domain: "games", state: "requires_adapter", permission: "per_action" },
  { id: "chess", name: "Chess environments", domain: "games", state: "planned", permission: "per_action" },
  { id: "checkers", name: "Checkers environments", domain: "games", state: "planned", permission: "per_action" },
  { id: "2d-games", name: "2D visual game environments", domain: "games", state: "requires_adapter", permission: "per_action" },
  { id: "3d-games", name: "3D visual game environments", domain: "games", state: "requires_adapter", permission: "per_action" },
  { id: "reinforcement-learning", name: "Reinforcement learning", domain: "training", state: "planned", permission: "none" },
  { id: "multilingual", name: "55+ language training", domain: "language", state: "planned", permission: "none" },
  { id: "connectome-graph", name: "Sparse connectome processing", domain: "neural", state: "foundation", permission: "none" },
  { id: "neural-visualizer", name: "Live 3D neural visualization", domain: "neural", state: "planned", permission: "none" },
  { id: "workflow-automation", name: "User-approved workflows", domain: "automation", state: "planned", permission: "scoped" }
];
