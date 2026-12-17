import type { CapacitorConfig } from "@capacitor/cli";

const config: CapacitorConfig = {
  appId: "ai.flyer.mobile",
  appName: "Flyer AI",
  webDir: "dist",
  android: { allowMixedContent: false }
};

export default config;
