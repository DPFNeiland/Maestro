/** Configuração do Vite para desenvolvimento, React e build de produção. */
import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  build: {
    rollupOptions: {
      input: {
        app: 'index.html',
      },
    },
  },
  server: {
    proxy: {
      // Requisições /api são encaminhadas ao backend local durante o
      // desenvolvimento, evitando configurar a URL completa nos componentes.
      '/api': { 
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
});
