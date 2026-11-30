# Changelog

Formato basado en [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/) y versionado semántico.

## [1.0.0] - 2026-11-30

Primera versión del MVP: el ciclo completo de un vehículo en una sede, de punta a punta.

### Funcionalidades
- **HU-01 / F-01** Ingreso por placa desde la cámara (simulador), con fecha, hora y sede.
- **HU-02 / F-02** Clasificación de carro y moto por el formato de la placa (patrón Strategy).
- **HU-03 / F-06** Lectura manual: bajo el umbral de confianza de la sede, el operador confirma o corrige la placa.
- **HU-04 / F-07** Control de cupos por tipo de vehículo; "LLENO" cuando no hay cupo y liberación al salir.
- **HU-05** Administración de tarifas diurna y nocturna por tipo de vehículo (RN-01, RN-02).
- **HU-06** Acceso por roles ADMIN y OPERADOR con HTTP Basic y contraseñas BCrypt.
- **HU-07 / F-03** Generación del cobro del día operativo (06:00 a 05:59) con el patrón State (RN-04, RN-05, RN-07).
- **HU-08 / F-04** Pago en efectivo idempotente con pase vigente hasta el fin del día operativo (RN-03).
- **HU-09 / F-05** Salida con barrera simulada que abre solo sin deudas y siempre muestra el motivo (RN-06).
- **HU-10** Consulta de eventos y cobros con filtros para el administrador.

### Calidad e infraestructura
- Docker Compose con PostgreSQL 16, backend (Java 21, Spring Boot 4.2) y frontend (React y Vite con Nginx).
- Migraciones Flyway V1 (esquema) y V2 (datos de la demo).
- Pruebas unitarias, de integración, de concurrencia y de seguridad en GitHub Actions.
- Documentación de la API con Swagger y del código con Javadoc, verificada en el CI.
