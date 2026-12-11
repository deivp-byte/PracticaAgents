# Memoria técnica — Sistema de gestión de biblioteca

## Propósito y alcance

Aplicación académica CRUD para un catálogo de libros, prestatarios y préstamos. Los requisitos aprobados están en `openspec/changes/gestion-biblioteca/`; el cambio conserva un registro por título/edición ISBN, un máximo de un préstamo activo por libro y el historial de préstamos devueltos. No incluye copias físicas, vencimientos, multas, autenticación ni reservas.

## Arquitectura

La interfaz Angular/TypeScript consume endpoints REST/JSON de Spring Boot. Los controladores validan solicitudes y delegan reglas en servicios; Spring Data JPA/Hibernate persiste libros, prestatarios y préstamos en PostgreSQL. El esquema y restricciones se encuentran en `backend/src/main/resources/schema.sql`. Docker ofrece PostgreSQL local con datos efímeros para desarrollo y pruebas. El diseño y el diagrama C4 están en [OpenSpec design](../openspec/changes/gestion-biblioteca/design.md#diagrama-c4-container); las decisiones de persistencia e historial se describen en [ADR-001](adr/ADR-001-postgresql-aiven.md) y [ADR-002](adr/ADR-002-historial-prestamos.md).

## Organización

- `backend/`: Maven, API, dominio, servicios, persistencia y pruebas.
- `frontend/`: Angular, integración compartida y funciones de catálogo, prestatarios y préstamos.
- `docs/`: ADR, evidencias, análisis e instrucciones.
- `openspec/`: requisitos, decisiones de diseño y tareas trazables.
- `.github/`: instrucciones, perfiles de agente y skill de calidad.
- `postman/`: colección API reproducible.
- `sessions/`: registro de ejecución y pendientes por sesión.

Los detalles de configuración local están en el README. `.env` no se versiona; Aiven no se ha conectado en esta ejecución.

## Evidencia de verificación

- Backend: `mvn -B -ntp test`; 37 pruebas pasan contra PostgreSQL 17.12 local.
- Mutaciones: `mvn -B -ntp org.pitest:pitest-maven:mutationCoverage`; 87/117 detectadas (74%), fuerza 90%, cobertura de líneas mutadas 87% (225/258). Tres mutantes de actualización fueron detectados por nuevas aserciones; el informe identifica otros supervivientes y 20 mutantes sin cobertura.
- API: `newman run postman\biblioteca-api.postman_collection.json --env-var "baseUrl=http://localhost:18080"`; 22 solicitudes, 32 aserciones y cero fallos.
- Frontend: `sessions/2026-12-10.md` registra lint, seis pruebas unitarias, build y tres flujos Playwright.
- La matriz de requisitos y evidencias está en [matriz-conformidad.md](matriz-conformidad.md).

## Restricciones y pendientes

El análisis SonarQube se ejecutó el 2026-12-11 en la instancia aislada de PracticaAgents (Community Build 26.12.0.136340, `127.0.0.1:9001`) con un token de proyecto guardado solo en el `.env` ignorado. Baseline (`73f750cac69e215d6e26fe96bc205a97fda2e712`) y final usaron el mismo scanner Maven y la misma configuración: Quality Gate PASSED en ambos, 0 bugs, 0 vulnerabilidades, 0 hotspots, duplicación 0,0 %, ratings A (884 → 887 ncloc). Los 2 code smells `java:S8786` del baseline, por backtracking en la regex del correo, se corrigieron con cuantificadores posesivos y el final queda con 0 issues. La cobertura figura como 0,0 % porque el análisis compila sin ejecutar tests y el proyecto no genera informe JaCoCo; la cobertura real se evidencia con JUnit y PIT. Resultados en [sonarqube-local.md](sonarqube-local.md); el 403 histórico en [diagnostico-sonarqube.md](diagnostico-sonarqube.md).

La investigación sobre métricas de Copilot explica que este entorno no proporcionó cifras autorizadas de tokens/coste; los valores de PIT no son métricas de IA. La evidencia detallada y fuentes están en [investigacion-agentes.md](investigacion-agentes.md).
