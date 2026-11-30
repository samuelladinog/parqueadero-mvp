import { defineConfig, loadEnv } from 'vite'
import react from '@vitejs/plugin-react'

// En desarrollo, /api y /actuator se envían al backend de Spring Boot (puerto 8080),
// así el navegador no necesita CORS y las credenciales viajan en la misma petición.
export default defineConfig(({ mode }) => {
  const entorno = loadEnv(mode, '.', 'VITE_')
  const backend = entorno.VITE_BACKEND_URL || 'http://localhost:8080'

  return {
    plugins: [react()],
    server: {
      port: 5173,
      proxy: {
        '/api': backend,
        '/actuator': backend,
      },
    },
  }
})
