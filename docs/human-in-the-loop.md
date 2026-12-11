# Caso Human-in-the-Loop

## Recomendación revisora

En la revisión de conformidad previa a este ciclo se señalaron dos asuntos: faltaba el diagrama C4 Mermaid exigido por el enunciado y no había evidencia válida de SonarQube porque el servidor había denegado la carga de analizadores con `403 Insufficient privileges`.

La recomendación fue completar el artefacto C4 y mantener SonarQube pendiente, sin inventar resultados ni eludir permisos. Esta decisión no cambia reglas ni comportamiento de la aplicación.

## Decisión humana

La estudiante respondió: **«ahora sabiendo lo que falta crea un plan de ejecucion y ejecutalo para cumplir con la practica»**. La instrucción aceptó trabajar sobre las brechas comunicadas y pidió ejecutar el plan, manteniendo el límite de autorización para SonarQube.

## Resultado aplicado

- Se incorporó el diagrama Mermaid C4 Container a `openspec/changes/gestion-biblioteca/design.md` y se enlazó desde `README.md`.
- No se modificó el comportamiento funcional ni el esquema de datos.
- SonarQube sigue sin baseline ni análisis final; no se intentó usar credenciales predeterminadas ni superar el `403`.
- La estudiante conserva la decisión de habilitar una identidad/token autorizado y de aceptar la entrega final.

## Evidencia

- Mensaje humano de aprobación citado arriba en la conversación de trabajo del 10-12-2026.
- `openspec/changes/gestion-biblioteca/design.md` — decisión de arquitectura y diagrama.
- `openspec/changes/gestion-biblioteca/tasks.md` — TASK-15 permanece abierta por SonarQube.
- `sessions/2026-12-10.md` — salida observada del bloqueo SonarQube.
