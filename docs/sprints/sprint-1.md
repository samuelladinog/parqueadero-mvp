# Sprint 1 – Un vehículo entra

**Periodo de la iteración en GitHub Projects:** del 26 al 28 de noviembre de 2026.

**Scrum Master:** Juan Gómez · **Product Owner:** Samuel Ladino · **Desarrollo:** Miguel Castrillón. Los tres integrantes participan en el desarrollo.

**Backlog comprometido:** HU-01 a HU-06, **27 puntos**.

**Corte de resultados:** cierre del 28 de noviembre de 2026. Los cambios integrados el 29 se documentan como trabajo finalizado fuera del Sprint 1.
**Nota Scrum:** la validación de asistentes, decisiones y acuerdos de la review y la retrospectiva debe realizarla el equipo; las propuestas de este documento no sustituyen ceremonias efectivamente realizadas.

## Objetivo del sprint

Conseguir el flujo de ingreso de un vehículo: identificar y clasificar la placa, resolver lecturas dudosas, comprobar los cupos disponibles por tipo, configurar tarifas y restringir las operaciones según los roles ADMIN y OPERADOR.

## Backlog y resultados al 28 de noviembre

| Historia | Responsable | Puntos | PR | Estado al finalizar Sprint 1 |
|---|---|---:|---|---|
| HU-01 – Registro de ingreso por placa | Samuel | 5 | #17 | **Integrada a `develop` el 28/11** |
| HU-02 – Clasificación carro/moto | Samuel | 8 | #16 | **Integrada a `develop` el 26/11** |
| HU-03 – Lectura manual por baja confianza | Samuel | 3 | #19 | No integrada al 28/11; integrada el 29/11 |
| HU-04 – Control de cupos | Miguel | 5 | #20 | No integrada al 28/11; integrada el 29/11 |
| HU-05 – Administración de tarifas | Juan | 3 | #22 | No integrada al 28/11; integrada el 29/11 |
| HU-06 – Acceso por roles | Juan | 3 | #21 | No integrada al 28/11; integrada el 29/11 |
| **Total del sprint** | | **27** | | **13 puntos integrados; 14 pendientes al cierre** |

**Criterio de terminado para el burndown:** solo se suman los puntos de historias cuyo PR se integró en `develop` dentro del periodo de la iteración. Una historia con código listo, CI verde o PR abierto no se computa como terminada hasta integrarse. Así, HU-03, HU-04, HU-05 y HU-06 se consideran **trabajo del Sprint 1 finalizado después de su cierre**, aunque posteriormente hayan quedado integradas al producto.

## Evidencias y avances

- **HU-02 (8 pts):** clasificación de placas de carro y moto con reglas intercambiables; PR #16 integrado el 26/11.
- **HU-01 (5 pts):** caso de uso y API de ingreso por placa con persistencia; PR #17 integrado el 28/11.
- **HU-03 (3 pts):** validación de lectura dudosa y corrección manual; PR #19 integrado el 29/11, fuera del periodo.
- **HU-04 (5 pts):** disponibilidad, ocupación y liberación de cupos por tipo de vehículo; PR #20 integrado el 29/11, fuera del periodo.
- **HU-05 (3 pts):** tarifas diurna/nocturna, excepciones de dominio y búsqueda por hora —incluido cruce de medianoche—; PR #22 integrado el 29/11, fuera del periodo. Requiere verificar la coordinación con cupos para la configuración administrativa de capacidad.
- **HU-06 (3 pts):** autenticación HTTP Basic, contraseñas BCrypt y roles ADMIN/OPERADOR; PR #21 integrado el 29/11, fuera del periodo.
- **Datos iniciales:** la migración V2, gestionada por Samuel en el PR #24, se integró después del Sprint 1 y no se contabiliza en los puntos de esta iteración.

## Burndown – puntos pendientes

| Corte | Puntos comprometidos | Puntos terminados acumulados | Puntos pendientes |
|---|---:|---:|---:|
| 26/11, inicio | 27 | 0 | 27 |
| 26/11, cierre | 27 | 8 (HU-02) | 19 |
| 27/11, cierre | 27 | 8 | 19 |
| 28/11, cierre | 27 | 13 (HU-02 y HU-01) | **14** |

![Burndown del Sprint 1](../evidencias/burndown-sprint-1.png)

**Método:** se descuentan los puntos de historias fusionadas en `develop` hasta el cierre de cada fecha. La línea ideal es una referencia de reducción uniforme; la línea real utiliza las integraciones verificables de los PR. Las historias integradas el 29/11 no modifican retrospectivamente el cierre del 28/11.

## Evidencia de GitHub Projects Insights

Se configuró en el tablero del equipo una gráfica **«Sprint 1 - Seguimiento de puntos»**, filtrada por las seis historias de la iteración y por la suma de `Estimacion (pts)`. La captura corresponde al periodo **26–28 de noviembre de 2026**. El seguimiento al cierre corresponde a **13 puntos completados y 14 pendientes**. La gráfica de Insights muestra puntos abiertos y completados; el gráfico anterior es el burndown de pendientes elaborado a partir de las fechas de merge.

![Seguimiento del Sprint 1 en GitHub Projects Insights](../evidencias/insights-sprint-1.png)

**Verificación de la captura:** GitHub Projects Insights muestra seis historias con el filtro `sprint:"Sprint 1" is:issue`, la ventana 26–28/11 y, al cierre, 13 puntos completados frente a 14 pendientes.

## Sprint review – balance del cierre

**Resultado verificable:** HU-01 y HU-02 quedaron integradas dentro del Sprint 1. Las cuatro restantes se completaron después del periodo y se reflejan como pendientes al cierre; el flujo completo del ingreso no estaba integrado en `develop` durante el sprint. Las integraciones posteriores permitirán una demostración conjunta del sistema.

**Aspectos para validar en la reunión con el equipo:** fecha, asistentes, funcionalidades realmente demostradas, comentarios del Product Owner, aceptación de historias, alcance trasladado a la siguiente iteración y acuerdos finales.

## Retrospectiva – insumos para confirmar con el equipo

### Qué salió bien

- La clasificación de vehículos y el ingreso por placa pudieron integrarse durante la iteración.
- Los PR permitieron revisar código y automatizar verificaciones mediante GitHub Actions.
- La separación en ramas evitó integrar cambios incompletos directamente en `develop`.

### Qué se debe mejorar

- Se comprometieron 27 puntos para un periodo de tres días y solo 13 quedaron integrados antes del cierre.
- Hubo dependencias entre ingreso, control de cupos, roles, tarifas y cobros que retrasaron la integración conjunta.
- Los contratos entre capas y equipos deben acordarse antes de implementar historias dependientes.

### Acciones propuestas

1. Priorizar el cierre e integración de HU-03, HU-04, HU-05 y HU-06 antes de conectar cobros y salidas.
2. Comprobar los contratos compartidos mediante pruebas de integración con PostgreSQL.
3. Mantener los puntos y fechas del tablero alineados con los estados reales de los PR.
4. Guardar capturas reales y resultados de pruebas de cada flujo mostrado al docente.

**Aclaración:** estos son insumos propuestos. No se afirman acuerdos ni ceremonias que el equipo no haya confirmado.

## Transición al Sprint 2

El Sprint 2 está configurado en el tablero del **29 al 30 de noviembre de 2026**. Su backlog inicial incluye HU-07 (5 puntos), HU-08 (3), HU-09 (3) y HU-10 (3): **14 puntos**. Además, al cierre del Sprint 1 quedaron **14 puntos pendientes** de HU-03, HU-04, HU-05 y HU-06. La integración de estas últimas se realizó el 29/11, fuera del Sprint 1; su seguimiento en el Sprint 2 debe conservar esa trazabilidad.

**Pendientes documentales:** confirmar la review y retrospectiva con asistentes y acuerdos reales, y completar la tabla de iteraciones con el cierre del Sprint 2.
