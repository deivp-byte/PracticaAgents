# Skill y perfiles especializados

La práctica mantiene una capacidad reutilizable de revisión y perfiles con permisos limitados. Los perfiles son complementarios; ninguno sustituye las pruebas ni la aceptación de la estudiante.

## Skill reutilizable

`.github/skills/library-quality-review/SKILL.md` define el objetivo, los casos de uso, las reglas de evidencia, las restricciones y ejemplos de una revisión de calidad/conformance. No preautoriza herramientas ni contiene scripts: quien la use conserva solo los permisos del entorno anfitrión.

## Perfiles de revisión

| Perfil | Responsabilidad | Herramientas permitidas | Denegado por diseño | Momento |
|---|---|---|---|---|
| `.github/agents/sonarqube-quality-analyst.agent.md` | Interpretar problemas y métricas SonarQube; comparar análisis del mismo alcance. | `read`, `search` | Editar código/configuración, inventar métricas, sortear autorización o declarar cero hallazgos sin análisis. | Después de las pruebas, cuando existan resultados Sonar, antes de priorizar correcciones. |
| `.github/agents/test-engineer.agent.md` | Mapear aceptación a JUnit 5/Mockito, integración, API, E2E y PIT; evaluar mutantes supervivientes. | `read`, `search` | Modificar pruebas por defecto, alterar producción para ocultar fallos o dispensar criterios. | Tras implementar una tarea y antes de aceptar la regresión. |
| `.github/agents/openspec-conformance-auditor.agent.md` | Relacionar requisitos aprobados, implementación y evidencia; detectar desviaciones. | `read`, `search` | Editar archivos o aprobar requisitos sin evidencia. | En el cierre de cada capacidad y en la revisión final. |
| `.github/agents/multi-agent-orchestration-designer.agent.md` | Diseñar dependencias, asignaciones y controles para trabajo concurrente. | `read`, `search` | Iniciar workers o modificar archivos compartidos sin un plan aprobado. | Antes de dividir una tarea independiente entre agentes. |

En perfiles de agente, la lista `tools` restringe las herramientas disponibles; al omitirla, el agente podría recibir todas las herramientas del entorno. Se prefieren perfiles de solo lectura para revisión. La skill omite `allowed-tools` para no preautorizar comandos de shell.

## Control humano

El agente puede analizar y recomendar. La estudiante conserva la decisión sobre alcance, cambios de producto, correcciones y aceptación final. Si una revisión detecta trabajo fuera de OpenSpec, primero se actualizan los artefactos y se obtiene aprobación humana.

## Fuentes de formato

- [GitHub Copilot: Agent skills](https://docs.github.com/en/copilot/concepts/customizations/agent-skills)
- [GitHub Copilot: Adding agent skills](https://docs.github.com/en/copilot/how-tos/copilot-on-github/customize-copilot/customize-cloud-agent/add-skills)
- [GitHub Copilot: Custom agents](https://docs.github.com/en/copilot/concepts/customizations/custom-agents)
