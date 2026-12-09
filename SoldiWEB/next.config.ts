import type { NextConfig } from "next";

const nextConfig: NextConfig = {
  output: "standalone",
  // O selo do Next (só em desenvolvimento) cobria o menu do celular e os botões de tema.
  devIndicators: false,
  // A raiz não tem página própria: quem chega nela vai para o login.
  async redirects() {
    return [{ source: "/", destination: "/login", permanent: false }];
  },
  turbopack: {
    rules: {
      "*.css": {
        loaders: ["@tailwindcss/turbopack"],
        as: "*.css",
      },
    },
  },
};

export default nextConfig;
