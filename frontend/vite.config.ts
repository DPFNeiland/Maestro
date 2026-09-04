import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  build: {
    rollupOptions: {
      input: {
        app: 'index.html',
        dashboard: 'ProjetoIntegradoIV.html',
      },
    },
  },
  server: {
    proxy: {
      // qualquer requisição que começar com /api será interpretada pelo Vite e redirecionada para http://localhost:8080
      '/api': { 
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
});
