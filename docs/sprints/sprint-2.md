# Sprint 2 – Cobro, pago, salida y consultas

**Periodo de GitHub Projects:** 29–30 de noviembre de 2026.

**Product Owner:** Samuel Ladino. **Scrum Master:** Juan Gómez. **Equipo de desarrollo:** Samuel Ladino, Juan Gómez y Miguel Castrillón.

**Corte de seguimiento:** madrugada del 30/11/2026, con las integraciones de las historias realizadas el 29 de noviembre (hora de Colombia).

**Estado documental:** avance técnico verificado. La review, la retrospectiva y el cierre formal del sprint deben ser validados por el equipo; no se declaran realizadas.

## Objetivo

Completar el recorrido: ingreso de vehículo, asignación de cupo, generación de cobro, registro de pago idempotente, autorización de salida y consultas administrativas. Integrar la interfaz React, las migraciones de base de datos y la documentación necesaria para la demostración del MVP.

## Backlog comprometido del Sprint 2

| HU | Historia | Responsable según PR | Puntos | PR | Fecha de integración a `develop` (Colombia) | Estado al corte |
|---|---|---|---:|---|---|---|
| HU-07 | Generación de cobro del día operativo | Samuel | 5 | #25 | 29/11, noche | Integrada |
| HU-08 | Registro de pago en efectivo idempotente | Samuel | 3 | #26 | 29/11, noche | Integrada |
| HU-09 | Salida con barrera simulada | Samuel | 3 | #28 | 29/11, noche | Integrada |
| HU-10 | Consulta de eventos y cobros | Miguel | 3 | #30 | 29/11, noche | Integrada |
| **Total del backlog original** | | | **14** | | | **14 puntos integrados** |

Los cuatro PR aparecen fusionados en `develop` en el historial de GitHub. Esto **no equivale por sí solo a una demostración completa en los tres contenedores**, cuya validación integral corresponde al equipo.

## Trabajo arrastrado del Sprint 1 (trazabilidad separada)

Al cierre del Sprint 1 (28/11) había **14 puntos pendientes** de historias comprometidas previamente. Se integraron el 29/11, por fuera del periodo de su sprint original:

| HU | Puntos | PR | Integración |
|---|---:|---|---|
| HU-03 – Lectura manual por baja confianza | 3 | #19 | 29/11 |
| HU-04 – Control de cupos por tipo | 5 | #20 | 29/11 |
| HU-05 – Administración de tarifas | 3 | #22 | 29/11 |
| HU-06 – Acceso por roles | 3 | #21 | 29/11 |
| **Total arrastrado** | **14** | | **Integrado el 29/11** |

**Regla de conteo:** estos 14 puntos no se agregan a los 14 puntos del *backlog original* del Sprint 2 para presentar falsamente una mayor velocidad planificada. Se informa por separado el trabajo pendiente completado durante esta iteración.

## Integraciones y entregables complementarios

| Elemento | Evidencia | Resultado técnico |
|---|---|---|
| Datos iniciales PostgreSQL (sede, 2 usuarios demo, 4 tarifas, 7 cupos) | PR #24 | Integrado el 29/11; migración Flyway V2 |
| Docker Compose de frontend, backend y PostgreSQL | PR #27 | Integrado el 29/11 |
| Frontend React, inicio de sesión y carril de entrada | PR #29 | Integrado el 29/11 |
| Frontend: salida, caja, tarifas, consultas | PR #32 | Integrado el 29/11 |
| Swagger y README de uso y despliegue | PR #33 | Integrado el 29/11 |
| Javadoc y verificación documental | PR #34 | Integrado el 29/11 |
| Release 1.0.0 → `main` y tag `v1.0.0` | PR #35 | Fusionado; tag `v1.0.0` verificado en GitHub el 30/11 |
| Corrección histórica del Sprint 1 | PR #31 | Documento, burndown y captura actualizados en commit `0f91e7f`; pendiente de revisión e integración |

## Seguimiento de puntos – historia original de Sprint 2

| Corte | Puntos al inicio | Puntos integrados acumulados | Pendientes |
|---|---:|---:|---:|
| 29/11 inicio | 14 | 0 | 14 |
| 29/11, después de las integraciones | 14 | 14 | 0 |
| 30/11 cierre oficial | — | — | **Por registrar tras el cierre** |

**Método:** cuentan los PR integrados a `develop`; el intervalo anterior corresponde a seguimiento del 29, no a una review realizada. No confundir historias del Sprint 2 con las arrastradas del Sprint 1. El cierre de la iteración debe cotejarse con GitHub Projects.

## Evidencia de calidad y criterios de aceptación

- **HU-07:** cobro único por placa, sede y día operativo; tarifa del primer ingreso; período 06:00–05:59; moto con valor $0; patrón State para el ciclo de vida del cobro.
- **HU-08:** pago en efectivo, idempotencia, validación de claves repetidas y pase con vigencia según día operativo.
- **HU-09:** barrera simulada: no abre con cobro pendiente o pase vencido; registra salida autorizada y libera cupo; controla el reingreso de vehículo ya estacionado.
- **HU-10:** consultas administrativas de eventos y cobros por placa, fecha y estado, con mensaje sin resultados.
- **Pruebas:** GitHub Actions verificó los PR; en el PR #35 Samuel reporta 195 pruebas en `develop`, con 31 de integración en CI. Dato reportado por el responsable, no ejecución independiente del autor de este documento.
- **Pendiente de demostración:** prueba de extremo a extremo en Docker Compose con datos iniciales reales; capturas de interfaz, resultado de pruebas y video de la demostración.

## Sprint review – resultados verificables y espacios para validar

**Avance técnico:** HU-07 a HU-10 integradas el 29/11; interfaz de todas las pantallas y apoyo de infraestructura en `develop`. La comprobación funcional de los ocho escenarios del docente se registra durante la demostración real.

**Fecha de la review:** pendiente.

**Asistentes:** pendiente de confirmar con Samuel y Miguel.

**Funciones mostradas efectivamente:** pendiente de registrar.

**Comentarios y aceptación del Product Owner:** pendiente de registrar.

**Conclusión del sprint al 30/11:** pendiente de confirmar.

## Retrospectiva – propuestas para la reunión

**Fortalezas observables:** uso de PR y revisiones cruzadas, separación de responsabilidades, automatización de pruebas, coordinación de dependencias HU-05→07→08→09, y correcciones antes del merge.

**Dificultades observables:** integración de muchas ramas cerca de la entrega, revisión de fechas del tablero, dependencia de un entorno Docker completo para evidencias y documentación técnica contra reloj.

**Acciones por discutir:** fijar fechas y puntos antes de comenzar, reservar tiempo para pruebas conjuntas, automatizar capturas de evidencia respetando privacidad y preparar la liberación con una lista de control anticipada. Estas propuestas **no se atribuyen al equipo como acuerdos ya alcanzados**.

## Pendientes antes de la exposición

1. Ejecutar los tres contenedores, comprobar acceso, Swagger y ocho escenarios de demostración.
2. Reunir capturas reales para manuales y video; no utilizar pantallas recreadas como evidencia.
3. Incorporar los diagramas realizados por el equipo y el costo real de infraestructura de la calculadora seleccionada.
4. Verificar el despliegue local del código liberado como `v1.0.0`, ya integrado a `main` mediante el PR #35.
5. Obtener revisión e integración del PR #31, que ya contiene fechas, burndown y captura actualizados.
6. Registrar asistentes, acuerdos, aceptación y resultados reales de review/retro; realizar revisión documental final del equipo.

**Fuentes:** [repositorio](https://github.com/samuelladinog/parqueadero-mvp), [tablero Scrum](https://github.com/users/samuelladinog/projects/1) y PR #16, #17, #19–#22, #24–#35, consultados el 30 de noviembre de 2026.
