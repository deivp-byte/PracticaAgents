---
name: library-quality-review
description: Revisa la calidad y conformidad de la aplicación de biblioteca usando OpenSpec y evidencias reproducibles. Úsala antes de aceptar cambios o preparar la memoria técnica.
---

# Revisión de calidad de la biblioteca

## Objetivo

Evaluar cambios y estado del proyecto contra los requisitos aprobados, sin confundir código presente con comportamiento probado ni métricas ausentes con valores cero.

## Cuándo utilizarla

- Antes de aceptar una tarea OpenSpec o preparar una entrega.
- Al revisar resultados de JUnit/Mockito, integración PostgreSQL, API, Playwright, PIT o SonarQube.
- Al preparar una matriz de trazabilidad o identificar riesgos pendientes.

## Reglas

1. Lee `openspec/changes/gestion-biblioteca/proposal.md`, `specs/`, `design.md`, `tasks.md` y los ADR relacionados con el área.
2. Vincula cada hallazgo a un requisito o escenario, una ruta de implementación y evidencia ejecutada; separa “implementado”, “probado” y “no verificado”.
3. Prefiere salidas de herramientas y reportes existentes. Indica el comando, alcance y resultado solo si observaste la salida.
4. Para PIT, distingue `KILLED`, `SURVIVED` y `NO_COVERAGE`; analiza el comportamiento afectado antes de proponer una prueba.
5. Si falta SonarQube, Aiven u otro acceso, registra la respuesta y el paso mínimo para desbloquearlo; nunca inventes métricas ni eludas permisos.
6. Entrega primero riesgos y discrepancias, luego una matriz breve con requisito, implementación, pruebas y estado.

## Restricciones

- No edites código, especificaciones ni pruebas durante una revisión.
- No amplíes alcance ni cambies reglas de producto; solicita primero una actualización OpenSpec aprobada.
- No solicites, muestres ni guardes secretos.
- No envíes código, prompts o registros del proyecto a servicios externos no autorizados.
- No apruebes cambios ni marques tareas completadas en nombre de la estudiante.
- No infieras cobertura o resultados Sonar desde PIT, desde nombres de pruebas o desde el código fuente.

## Ejemplos de uso

- “Revisa `TASK-12` y relaciona cada escenario de préstamos con el servicio, las pruebas JUnit y el flujo Playwright.”
- “Interpreta el informe PIT de `backend/target/pit-reports/`; separa mutantes supervivientes de código sin cobertura y propone pruebas.”
- “Comprueba si la evidencia SonarQube contiene baseline y análisis final del mismo alcance. No ejecutes ni cambies nada.”
