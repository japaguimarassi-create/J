import type { Metadata, Viewport } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "Global Executor — Terminal",
  description: "Execute código de dezenas de linguagens em um terminal global.",
  applicationName: "Global Executor",
  appleWebApp: { capable: true, statusBarStyle: "black-translucent", title: "Executor" }
};

export const viewport: Viewport = {
  width: "device-width",
  initialScale: 1,
  themeColor: "#070b09"
};

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return <html lang="pt-BR"><body>{children}</body></html>;
}
