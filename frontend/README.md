# Frontend – Parqueadero MVP

Interfaz web en React + Vite para el operador y el administrador.

## Requisitos

- Node.js 20 o superior
- El backend corriendo en `http://localhost:8080` (ver el README principal)

## Ejecutar en desarrollo

```bash
cd frontend
npm install
npm run dev
```

Abrir `http://localhost:5173`. Las peticiones a `/api` se envían al backend por el proxy de Vite (`vite.config.js`).
Para usar otro backend: crear `frontend/.env.local` con `VITE_BACKEND_URL=http://otro-host:8080`.

## Usuarios de prueba (migración V2)

| Rol | Correo | Contraseña |
| --- | --- | --- |
| Administrador | admin@parqueadero.local | Admin2026* |
| Operador | operador@parqueadero.local | Operador2026* |

## Pantallas

| Pantalla | Rol | Historia | Estado |
| --- | --- | --- | --- |
| Inicio de sesión | Todos | HU-06 | Lista |
| Carril de entrada (cámara simulada, digitación manual y validación de lectura dudosa) | Operador, Admin | HU-01, HU-03 | Lista |
| Carril de salida | Operador, Admin | HU-09 | Pendiente |
| Caja | Operador, Admin | HU-08 | Pendiente |
| Tarifas | Admin | HU-05 | Pendiente |
| Consultas | Admin | HU-10 | Pendiente |

## Comandos

- `npm run build`: compila a `dist/`
- `npm run lint`: revisa el código con ESLint
