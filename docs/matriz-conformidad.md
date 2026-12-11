# Matriz de conformidad de la práctica

Estado de evidencia local del proyecto frente a OpenSpec y al enunciado. “Verificado localmente” no acredita despliegue en Aiven (Aiven no está conectado).

| Requisito | Implementación / fuente | Evidencia | Estado |
|---|---|---|---|
| Libros: CRUD, campos y validación ISBN único normalizado | `backend/src/main/java/es/biblioteca/catalogo/`; CAT-REQ-01–02 | `LibroServiceTest`; Postman solicitudes 01–06; JUnit 37/37 | Verificado localmente |
| Prestatarios: CRUD, correo único/normalizado y validado | `backend/src/main/java/es/biblioteca/prestatarios/`; PRE-REQ-01 | `PrestatarioServiceTest`, `ApiControllersTest`; Postman 07–11; JUnit 37/37 | Verificado localmente |
| Préstamo/devolución, máximo uno activo, historial persistente | `backend/src/main/java/es/biblioteca/prestamos/`; PREST-REQ-01–02; ADR-002 | `PrestamoServiceTest`, `PrestamoApiPersistenceTest`; Postman 12–18; JUnit 37/37 | Verificado localmente |
| PostgreSQL real, errores y reglas de borrado | `backend/src/main/resources/schema.sql`; API `400/404/409`; ADR-001 | PostgreSQL 17.12 en Docker; `PostgresPersistenceTest`; Newman; configuración local | Verificado localmente; Aiven no conectado |
| Interfaz Angular y pruebas E2E | `frontend/src/app/features/`; `frontend/e2e/` | `sessions/2026-12-10.md`: lint, 6 pruebas unitarias, build y 3 flujos Playwright observados | Verificado en sesión registrada |
| Análisis de mutaciones | PIT; informe `backend/target/pit-reports/index.html` | `docs/analisis-mutantes-pit.md`: 87/117 detectadas; tres supervivientes anteriores ahora KILLED | Verificado localmente; quedan supervivientes/no cubiertas |
| Pruebas API reproducibles | `postman/biblioteca-api.postman_collection.json` | `docs/pruebas-postman.md`: Newman 6.2.3, 22 solicitudes, 32 aserciones, 0 fallos | Verificado localmente |
| Diseño y ciclo specification-first | `openspec/changes/gestion-biblioteca/`; `docs/adr/` | Propuesta, tres specs, diseño C4 Mermaid, ADR-001/002 y tareas; `openspec validate --all --strict --no-interactive` | Validación estricta correcta; cierre de tareas condicionado |
| Skill/agentes y Human-in-the-Loop | `.github/skills/`, `.github/agents/` | `docs/agentes-y-skill.md`, `docs/human-in-the-loop.md` | Documentado |
| Tokens, contexto, memoria y orquestación | Fuentes oficiales y perfiles locales | `docs/investigacion-agentes.md` separa observabilidad real de recomendaciones; no hay cifras locales autorizadas | Documentado; sin métricas propias |
| SonarQube baseline y análisis final | Instancia PracticaAgents: Community Build 26.12.0.136340, `127.0.0.1:9001`, proyecto `practicaagents-biblioteca`, scanner Maven | Baseline `73f750c` y final ejecutados el 2026-12-11 con la misma configuración: Quality Gate PASSED en ambos; 0 bugs/vulnerabilidades/hotspots, 0 issues en el final (los 2 code smells `java:S8786` del baseline, por la regex de correo, se corrigieron), ratings A. Ver `docs/sonarqube-local.md` | Verificado localmente |
| Repositorio y protección de secretos | Git local; `.gitignore`, `.env.example` | TASK-16 y estado actual de Git; `.env` local ignorado | Verificado localmente |

## Bloqueos y alcance de aceptación

OpenSpec informa 24/24 tareas completas. TASK-15 se cerró con los análisis SonarQube baseline (`73f750cac69e215d6e26fe96bc205a97fda2e712`) y final, ambos con Quality Gate PASSED. No se fabrican métricas ni se elude la autorización. El PDF exige PostgreSQL real, no Aiven en particular; PostgreSQL local de Docker cubre el requisito técnico, pero Aiven no está conectado.
