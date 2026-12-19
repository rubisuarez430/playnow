import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Configuración de Vite para el proyecto React de PlayNow.
// La aplicación se publica en la ruta /app/ del servidor Spring Boot.
export default defineConfig({
  base: '/app/',
  plugins: [react()],
  server: { port: 5173, open: '/app/' }
});
