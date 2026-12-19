import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Vite configuration for the PlayNow React app.
// The app is served under the /app/ path of the Spring Boot server.
export default defineConfig({
  base: '/app/',
  plugins: [react()],
  server: { port: 5173, open: '/app/' }
});
