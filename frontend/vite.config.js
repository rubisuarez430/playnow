import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Configuración de Vite para el proyecto React de PlayNow
export default defineConfig({
  plugins: [react()],
  server: { port: 5173, open: true }
});
