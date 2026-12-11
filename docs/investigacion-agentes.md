# Investigación aplicada: tokens, contexto y orquestación

**Alcance:** propuesta para este CRUD y una arquitectura futura diez veces mayor. Se distinguen capacidades descritas por fuentes oficiales, observaciones de este entorno y recomendaciones no medidas. No se estiman ahorros.

## 1. Tokens, coste y observabilidad

### Fuentes y datos disponibles

La documentación de GitHub indica que algunas superficies ofrecen `/context` para ver tokens de contexto y capacidad disponible; el contenido de mensajes, instrucciones, herramientas y resultados de herramientas ocupa esa ventana. También documenta compactación/resumen y la posibilidad de acotar salidas grandes ([gestión de contexto](https://docs.github.com/en/copilot/concepts/prompting-and-context/context-management)).

GitHub Copilot ofrece exportaciones y API de métricas para organizaciones/empresas. El esquema puede incluir `prompt_tokens_sum`, `output_tokens_sum`, llamadas, sesiones, cliente y modelo; los informes varían por agregación y disponibilidad ([API de métricas](https://docs.github.com/en/rest/copilot/copilot-usage-metrics), [esquema de ejemplo](https://docs.github.com/en/copilot/reference/copilot-usage-metrics/example-schema)). Su consulta requiere política habilitada y permisos organizativos/empresariales.

**Observado en este proyecto:** no hay mediciones de tokens o coste en los artefactos `sessions/` ni en la salida de pruebas. La telemetría local disponible no autorizó su lectura en esta revisión; por ello no se registran números. No hay costes por modelo o tarea que puedan atribuirse a la biblioteca. El modelo se selecciona en modo Auto en esta superficie, de modo que no se recomienda asumir un modelo concreto.

### Estrategia propuesta

1. Referenciar únicamente los artefactos y rutas necesarios para la tarea; preferir búsquedas acotadas y rangos de archivo a volcados completos.
2. Dividir cambios por capacidad y prerequisitos OpenSpec; en cada entrega, incluir solo contexto estable, requisito/tarea y evidencia requerida.
3. Resumir resultados de herramientas conservando el comando, estado, cifras y rutas de los reportes; no copiar logs irrelevantes ni secretos.
4. Compactar o abrir una sesión nueva al cambiar de tema, manteniendo las decisiones duraderas en OpenSpec/ADR y el estado temporal en `sessions/`.
5. Si la superficie muestra datos autorizados, medir tokens de entrada/salida, solicitudes, modelo/modo y créditos en el mismo nivel temporal. La API de uso organizativo no equivale automáticamente a coste por repositorio o por tarea.
6. Usar modelos pequeños, caché o routing solo si la plataforma y la política permiten seleccionarlos; comparar corrección y retrabajo junto con consumo, no solo velocidad.

**Experimento futuro:** comparar tareas equivalentes y no sensibles con contexto selectivo frente a amplio, repitiendo varias veces bajo la misma superficie y configuración. Registrar localmente métricas visibles, resultado de pruebas y retrabajo; etiquetar todo dato no expuesto como “no disponible”. Sin tokenizador/telemetría no convertir bytes, palabras, duración o número de herramientas en tokens ni en ahorro.

## 2. Contexto y memoria

El contexto conversacional es temporal: reúne instrucciones, mensajes, herramientas y salidas hasta el límite de la ventana. La compactación genera un resumen útil pero puede perder detalles textuales; no debe ser la única copia de decisiones críticas ([gestión de contexto](https://docs.github.com/en/copilot/concepts/prompting-and-context/context-management)).

Para este proyecto se propone esta memoria por capas:

| Información | Lugar persistente | Uso |
|---|---|---|
| Invariantes del proyecto y seguridad | `.github/copilot-instructions.md` | Contexto estable aplicable a la mayoría de tareas. |
| Comportamiento, aceptación y estado de trabajo | `openspec/changes/gestion-biblioteca/` | Fuente de verdad de requisitos y tareas. |
| Decisiones duraderas | `docs/adr/` | Contexto, decisión, alternativas y consecuencias. |
| Procedimientos reutilizables | `.github/skills/` | Instrucciones cargadas solo para tareas pertinentes. |
| Roles y permisos | `.github/agents/` | Instrucciones y herramientas específicas por especialista. |
| Estado de una jornada y continuidad | `sessions/` | Hechos ejecutados, pendientes y comandos; no secretos. |
| Historia y recuperación de cambios | Git | Diff y commits desde la inicialización local de este proyecto. |

Para un CRUD pequeño, OpenSpec, ADR y archivos versionados son una solución sencilla y auditable; una memoria vectorial o grafo añadiría dependencias, control de acceso y mantenimiento sin necesidad demostrada. Para un sistema diez veces mayor se podría evaluar búsqueda semántica con permisos por documento, fuentes enlazadas, versionado y caducidad; solo después de medir fallos de recuperación con un corpus de pruebas.

Las skills permiten cargar instrucciones y recursos por tarea; las instrucciones de repositorio dan contexto general y los agentes definen especialidades/herramientas ([skills](https://docs.github.com/en/copilot/concepts/customizations/agent-skills), [agentes](https://docs.github.com/en/copilot/concepts/customizations/custom-agents), [instrucciones de repositorio](https://docs.github.com/en/copilot/how-tos/copilot-on-github/customize-copilot/add-custom-instructions/add-repository-instructions)).

## 3. Orquestación y concurrencia

### Diseño propuesto para un proyecto diez veces mayor

```text
Coordinador / OpenSpec
├── Analista de requisitos (secuencial: fija contratos y criterios)
├── Backend (rama/worktree propio; API y persistencia)
├── Frontend (rama/worktree propio; consume contrato aprobado)
├── QA (después de integrar; pruebas unitarias, API y E2E)
└── Revisor de calidad (read-only; evidencia y riesgos)
```

El coordinador mantiene una única lista de tareas con dependencias. Primero se aprueban contrato y OpenSpec; backend y frontend solo se paralelizan cuando sus interfaces están fijadas y trabajan en rutas/ramas aisladas. QA depende de ambas implementaciones; el revisor inspecciona el resultado integrado y no edita. Cada handoff incluye objetivo, rutas autorizadas, pruebas observadas, decisiones y bloqueos.

### Controles y costes

- Evitar que dos agentes editen el mismo archivo; usar ramas/worktrees y revisar el diff antes de integrar.
- Ante decisiones contradictorias, detener la integración y elevar la cuestión de producto a la estudiante; no promediar ni resolver por mayoría de agentes.
- Asignar un propietario por archivo/entregable y una salida verificable para reducir duplicidad.
- Mantener criterios y resúmenes versionados para limitar contexto divergente.
- Paralelizar solo trabajos realmente independientes: subagentes añaden contexto repetido, síntesis, revisión y posibles correcciones. Para una tarea pequeña o una edición compartida, un flujo secuencial es más simple.
- Medir duración, uso de herramientas, tokens o créditos únicamente si la superficie los expone; este proyecto no cuenta con mediciones comparables que demuestren ahorro por paralelismo.

Este es un diseño, no un benchmark ejecutado. Los perfiles locales `context-cost-researcher.agent.md` y `multi-agent-orchestration-designer.agent.md` prohíben afirmar ahorros sin medida y recomiendan dependencias, permisos limitados y resolución humana de conflictos.

## Referencias consultadas

- Enunciado `Practica_IA_Agentica.pdf`, pp. 11–13 (investigación de tokens, contexto, memoria y orquestación).
- GitHub Docs, [Managing context for GitHub Copilot](https://docs.github.com/en/copilot/concepts/prompting-and-context/context-management), consultado 2026-12-10.
- GitHub Docs, [Copilot usage metrics API](https://docs.github.com/en/rest/copilot/copilot-usage-metrics) y [example schema](https://docs.github.com/en/copilot/reference/copilot-usage-metrics/example-schema), consultados 2026-12-10.
- GitHub Docs, [Agent skills](https://docs.github.com/en/copilot/concepts/customizations/agent-skills), [Custom agents](https://docs.github.com/en/copilot/concepts/customizations/custom-agents) e [instrucciones de repositorio](https://docs.github.com/en/copilot/how-tos/copilot-on-github/customize-copilot/add-custom-instructions/add-repository-instructions), consultados 2026-12-10.
- Evidencia local: `.github/copilot-instructions.md`, `.github/agents/`, `openspec/changes/gestion-biblioteca/`, `docs/adr/` y `sessions/2026-12-10.md`.
