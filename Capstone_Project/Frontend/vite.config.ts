import { defineConfig, loadEnv } from 'vite';
import react from '@vitejs/plugin-react';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const root = path.dirname(fileURLToPath(import.meta.url));
export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, path.resolve(root, ".."), '');
  return {
    root,
    plugins: [react()],
    server: { proxy: { '/api': { target: `http://127.0.0.1:${process.env.GATEWAY_PORT || env.GATEWAY_PORT || '4000'}`, changeOrigin: false } } },
    build: { outDir: 'dist', emptyOutDir: true, sourcemap: true },
  };
});
