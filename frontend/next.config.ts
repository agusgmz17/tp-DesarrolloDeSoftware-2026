import type { NextConfig } from "next";

// URL del backend Spring Boot. Se puede cambiar con la variable de entorno API_URL.
const API_URL = process.env.API_URL ?? "http://localhost:8080";

const nextConfig: NextConfig = {
  experimental: {
    agentFeedback: true,
  },
  cacheComponents: true,
  partialPrefetching: true,
  turbopack: {
    rules: {
      "*.css": {
        loaders: ["@tailwindcss/turbopack"],
        as: "*.css",
      },
    },
  },
  // El navegador siempre habla con Next.js (mismo origen); Next reenvía /api/* al backend.
  // Así la cookie de sesión de Spring viaja sola y no hace falta configurar CORS.
  async rewrites() {
    return [{ source: "/api/:path*", destination: `${API_URL}/api/:path*` }];
  },
};

export default nextConfig;
