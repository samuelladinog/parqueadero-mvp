# Parqueadero MVP

Sistema que automatiza el ingreso y la salida de vehículos de un parqueadero a partir de la lectura de la placa.
Registra los accesos, controla los cupos por tipo de vehículo, genera el cobro del día operativo, recibe el pago
en efectivo y decide si la barrera de salida abre.

Proyecto final de **Ingeniería de Software II** – Universidad Autónoma de Manizales, 2026.

| Rol | Integrante |
| --- | --- |
| Product Owner | Samuel Ladino |
| Scrum Master | Juan Gómez |
| Desarrollo | Miguel Castrillón |

Los tres integrantes desarrollan. El tablero Scrum está en
[GitHub Projects](https://github.com/users/samuelladinog/projects/1).

## Funcionalidades

| ID | Funcionalidad | Historia | Qué hace |
| --- | --- | --- | --- |
| F-01 | Ingreso por placa | HU-01 | El carril de entrada recibe la placa y su confianza (simulador de cámara) y registra el evento con fecha, hora y sede. |
| F-02 | Clasificación | HU-02 | `AAA123` es carro y `AAA12A` es moto (formato colombiano). |
| F-03 | Generación del cobro | HU-07 | Primer ingreso del día operativo (06:00 a 05:59) genera un cobro con la tarifa de esa franja. Único por placa, sede y día (restricción en la base de datos). |
| F-04 | Pago | HU-08 | Pago en efectivo desde la caja, idempotente, con pase vigente hasta el fin del día operativo. |
| F-05 | Salida | HU-09 | La barrera abre solo si el cobro está pagado, anulado o no existe, y la interfaz muestra por qué. |
| F-06 | Lectura manual | HU-03 | Por debajo del umbral de confianza de la sede, el operador confirma o corrige la placa y el evento queda como lectura manual. |
| F-07 | Cupos | HU-04 | Se asigna un cupo por tipo de vehículo; sin cupo responde "LLENO". La salida libera el cupo. |
| — | Tarifas | HU-05 | El administrador configura las tarifas diurna y nocturna por tipo de vehículo. |
| — | Roles | HU-06 | HTTP Basic con usuarios ADMIN y OPERADOR (contraseñas con BCrypt). |
| — | Consultas | HU-10 | El administrador consulta eventos y cobros con filtros. |

## Tecnologías

| Capa | Tecnología |
| --- | --- |
| Backend | Java 21, Spring Boot 4.2, Spring Data JPA, Spring Security, Flyway, springdoc-openapi |
| Base de datos | PostgreSQL 16 |
| Frontend | React 19, Vite 6, servido con Nginx en Docker |
| Infraestructura local | Docker Compose (PostgreSQL, backend y frontend) |
| Integración continua | GitHub Actions: pruebas de Maven con PostgreSQL en cada pull request a `develop` |

## Ejecutar con Docker Compose

Requisitos: Docker Desktop y Git.

```bash
git clone https://github.com/samuelladinog/parqueadero-mvp.git
cd parqueadero-mvp
cp .env.example .env      # en PowerShell: Copy-Item .env.example .env
docker compose up --build -d
```

| Servicio | Dirección |
| --- | --- |
| Interfaz web | http://localhost:5173 |
| API | http://localhost:8080 |
| Documentación de la API (Swagger) | http://localhost:8080/swagger-ui.html |
| Salud del backend | http://localhost:8080/actuator/health |

Flyway crea el esquema (V1) y carga los datos iniciales (V2) al arrancar el backend. Para empezar con la base vacía
otra vez: `docker compose down -v` (borra los datos).

### Usuarios de prueba

Los crea la migración V2. Son solo para la demostración: en producción se desactivan y se crean usuarios propios.

| Rol | Correo | Contraseña |
| --- | --- | --- |
| Administrador | admin@parqueadero.local | Admin2026* |
| Operador | operador@parqueadero.local | Operador2026* |

La V2 también crea la sede "Sede Principal" (umbral de confianza 85), las tarifas (carro $10.000 de día y $8.000
de noche, moto $0) y 7 cupos (5 de carro y 2 de moto, pocos a propósito para poder mostrar "LLENO").

### Recorrido de la demostración

1. Entrar como operador y registrar el ingreso de `ABC123` con confianza 95 %: se asigna un cupo y se genera el cobro.
2. Registrar `DEF458` con confianza 40 %: se pide validar la placa; corregirla a `DEF456` deja el evento como lectura
   manual. Si se intenta registrar otra vez `ABC123` sin que haya salido, se rechaza: no ocupa un segundo cupo.
3. En el carril de salida, leer `ABC123`: la barrera no abre porque el cobro está pendiente.
4. En la caja, buscar `ABC123` y registrar el pago en efectivo.
5. Volver a la salida: la barrera abre y el cupo se libera. Si el carro vuelve a entrar ese día, no se cobra de nuevo.
6. Registrar la moto `XYZ98B`: no genera cobro (tarifa $0) y sale sin pagar.
7. Entrar como administrador para ver las tarifas y las consultas.

## Desarrollo local sin Docker

Backend (necesita PostgreSQL y las variables de `.env`):

```bash
cd backend
./mvnw spring-boot:run      # en Windows: .\mvnw.cmd spring-boot:run
```

Frontend (necesita Node.js 20 o superior):

```bash
cd frontend
npm ci
npm run dev                 # http://localhost:5173, envía /api al backend en el puerto 8080
```

### Variables de entorno

| Variable | Uso | Ejemplo |
| --- | --- | --- |
| `DB_URL` | Conexión JDBC a PostgreSQL | `jdbc:postgresql://localhost:5432/parqueadero` |
| `DB_USER` | Usuario de la base de datos | `parqueadero` |
| `DB_PASSWORD` | Contraseña de la base de datos | (definir una propia) |
| `VITE_BACKEND_URL` | Backend al que el servidor de desarrollo del frontend envía `/api` | `http://localhost:8080` |

El archivo `.env` no se versiona; `.env.example` sirve de plantilla.

## Pruebas

```bash
cd backend
./mvnw test
```

Documentación del código (Javadoc en español de todas las clases y métodos públicos):

```bash
./mvnw javadoc:javadoc      # genera backend/target/reports/apidocs/index.html
```

El CI también genera el Javadoc con validación estricta: si una clase o un método queda sin documentar, falla.

Las pruebas unitarias corren siempre. Las de integración usan PostgreSQL y solo corren cuando existe la variable
`DB_URL` (el CI la define con su servicio de PostgreSQL).

## Arquitectura

Monolito modular por capas. El dominio no depende de Spring: las capas externas implementan sus puertos.

```
backend/src/main/java/co/edu/uam/parqueadero
├── dominio          Modelo, reglas de negocio y puertos (interfaces). Sin Spring.
├── aplicacion       Casos de uso: registrar ingreso y salida, generar cobro, pagar, cupos, tarifas, consultas.
├── infraestructura  Adaptadores: persistencia JPA y JDBC, lectores de placa, seguridad y configuración.
└── web              Controladores REST y traducción de errores a ProblemDetail.
```

**Patrones de diseño**

- **Strategy:** las reglas de clasificación de placas (`ReglaClasificacion`) son intercambiables.
- **Adapter:** la cámara LPR, la digitación manual y la validación del operador implementan el mismo puerto
  `LectorPlacas`; la cámara entrega la confianza de 0 a 1 y el adaptador la convierte a la escala 0 a 100.
- **State:** el ciclo de vida del cobro (`EstadoCobro`: pendiente, pagado, vencido, anulado) decide qué
  transiciones son válidas y si permite salir.

**Principios SOLID**

- **S:** `Placa` normaliza y valida; `ClasificadorVehiculo` solo clasifica.
- **O:** se agregan reglas de clasificación sin modificar el clasificador.
- **L:** cualquier lector de placas sirve para el ingreso y la salida.
- **I:** el carril de salida solo ve los puertos de lectura `ConsultaCobros` y `ConsultaEventos`.
- **D:** los casos de uso dependen de puertos del dominio, no de JPA.

## Endpoints

La lista completa, con ejemplos y la opción de probarlos, está en Swagger (`/swagger-ui.html`). Todos los errores
de negocio responden con `ProblemDetail`.

| Método y ruta | Rol | Descripción |
| --- | --- | --- |
| `GET /api/auth/yo` | Cualquiera autenticado | Nombre y rol del usuario |
| `POST /api/sedes/{id}/ingresos/camara` | OPERADOR, ADMIN | Ingreso desde la cámara (`plate`, `score` de 0 a 1) |
| `POST /api/sedes/{id}/ingresos/manual` | OPERADOR, ADMIN | Ingreso con la placa digitada |
| `POST /api/sedes/{id}/ingresos/validacion` | OPERADOR, ADMIN | Ingreso de una lectura dudosa validada por el operador |
| `POST /api/sedes/{id}/salidas/{camara, manual, validacion}` | Autenticado | Decisión de la barrera: `abre` y `motivo` |
| `GET /api/sedes/{id}/cobros/hoy?placa=` | Autenticado | Cobro del día operativo de la placa (204 si no tiene) |
| `POST /api/sedes/{id}/cobros/{cobroId}/pago` | Autenticado | Pago en efectivo idempotente (`claveIdempotencia`) |
| `GET /api/admin/sedes/{id}/tarifas` | ADMIN | Tarifas de la sede |
| `PUT /api/admin/sedes/{id}/tarifas/{tipo}/{franja}` | ADMIN | Crea o actualiza una tarifa |
| `GET /api/admin/eventos?placa=&fecha=` | ADMIN | Consulta de ingresos y salidas |
| `GET /api/admin/cobros?placa=&fecha=&estado=` | ADMIN | Consulta de cobros |
| `GET /actuator/health` | Público | Estado del servicio |

## Flujo de trabajo

- **GitFlow:** `main` (versiones liberadas), `develop` (integración), `feature/HU-XX-descripcion`, `release/x.y.z`.
- Cada cambio entra por pull request con al menos una aprobación de otro integrante y el CI en verde.
- Commits con [Conventional Commits](https://www.conventionalcommits.org/es/) en español.
- [Definición de terminado](docs/definicion-de-terminado.md) · [Roles](docs/roles.md) ·
  [Sprint 0](docs/sprints/sprint-0.md) · [Sprint 1](docs/sprints/sprint-1.md)
