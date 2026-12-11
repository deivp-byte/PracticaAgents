## 1. Decisiones de producto confirmadas

- [x] TASK-01 **Aprobar regla de préstamo activo**: máximo un préstamo activo por registro del catálogo, sin copias físicas. Trazabilidad: DESIGN-08, PREST-REQ-02, PREST-ACC-06.
- [x] TASK-02 **Acordar fechas**: fechas de calendario generadas por el sistema al prestar/devolver, sin vencimiento. Trazabilidad: PREST-REQ-01, PREST-ACC-01, PREST-ACC-04.
- [x] TASK-03 **Acordar correo e historial**: correo de formato básico, recortado y comparado sin distinguir mayúsculas; el historial conserva referencias actuales sin instantáneas. Trazabilidad: PRE-REQ-01, DESIGN-04–06, ADR-002.

## 2. Implementar por capacidad

- [x] TASK-04 Crear entidades y persistencia de libro, prestatario y préstamo conforme a campos y reglas aprobados. Depende de TASK-01–03. Trazabilidad: CAT-REQ-01, PRE-REQ-01, PREST-REQ-01.
- [x] TASK-05 Probar persistencia y restricciones de unicidad en PostgreSQL; documentar esquema inicial y configuración por variables de entorno sin secretos. Depende de TASK-04. Trazabilidad: ADR-001, CAT-REQ-02, PRE-REQ-01.
- [x] TASK-06 Implementar servicio CRUD de libros, validación ISBN normalizado y rechazo de borrado con historial. Depende de TASK-04–05. Trazabilidad: CAT-REQ-01–03.
- [x] TASK-07 Implementar servicio CRUD de prestatarios, correo normalizado y rechazo de borrado con historial. Depende de TASK-03–05. Trazabilidad: PRE-REQ-01.
- [x] TASK-08 Implementar creación, consulta y devolución de préstamos con fecha de calendario generada e historial; aplicar máximo un préstamo activo por libro. Depende de TASK-01–05. Trazabilidad: PREST-REQ-01–02.
- [x] TASK-09 Exponer API REST y errores 400/404/409 con JSON homogéneo y campo cuando aplique. Depende de TASK-06–08. Trazabilidad: CAT-ACC-03–08, PRE-ACC-02–09, PREST-ACC-02–07.

## 3. Verificar comportamiento

- [x] TASK-10 Añadir pruebas API/servicio de CRUD de libros y prestatarios, campos obligatorios, ISBN inválido/duplicado normalizado y correo inválido/duplicado. Depende de TASK-06–09. Trazabilidad: CAT-ACC-01–06, PRE-ACC-01–04 y PRE-ACC-08.
- [x] TASK-11 Añadir pruebas de recurso inexistente y borrado con/sin historial para libros y prestatarios. Depende de TASK-06–09. Trazabilidad: CAT-ACC-04, CAT-ACC-07–08, PRE-ACC-05–07.
- [x] TASK-12 Añadir pruebas de alta, referencias inexistentes, devolución, conservación/consulta de historial, devolución repetida y límite de préstamo activo. Depende de TASK-08–09. Trazabilidad: PREST-ACC-01–07, ADR-002.
- [x] TASK-13 Ejecutar pruebas de integración contra PostgreSQL local en Docker `tmpfs` y documentar salida observada; incluir unicidad, borrado protegido e historial persistido. La conexión a Aiven queda pendiente de credenciales locales. Depende de TASK-05–12. Trazabilidad: ADR-001, CAT-REQ-02–03, PRE-REQ-01, PREST-REQ-01.
- [x] TASK-14 Construir interfaz Angular para operaciones especificadas y probar flujos observables con Playwright. Depende de TASK-09–13. Trazabilidad: CAT-REQ-01, PRE-REQ-01, PREST-REQ-01.
- [x] TASK-15 Ejecutar JUnit 5, Playwright, PIT y SonarQube y registrar comandos y resultados reales. JUnit, Playwright y PIT verificados. SonarQube 26.12.0.136340 (`127.0.0.1:9001`, proyecto `practicaagents-biblioteca`): baseline `73f750c` y final con Quality Gate PASSED; 0 bugs, 0 vulnerabilidades, 0 hotspots, 2 code smells en baseline (java:S8786, regex de correo) y 0 en el final tras corregirlos, duplicación 0,0 %, ratings A; 884 → 887 ncloc. Detalle en `docs/sonarqube-local.md`. Depende de TASK-10–14.

TASK-01–03 se completaron mediante decisiones explícitas de la estudiante. TASK-04–14 están completadas. Verificaciones observadas: 37 pruebas Maven pasan contra PostgreSQL 17 local; PIT detecta 87/117 mutaciones (74%), fuerza 90% y cobertura de líneas mutadas 87% (225/258); Newman ejecuta 22 solicitudes y 32 aserciones sin fallos. Frontend: lint, 6 pruebas unitarias, build y 3 flujos Playwright pasan según el registro de sesión. TASK-15 completada: análisis SonarQube baseline y final ejecutados el 2026-12-11, ambos con Quality Gate PASSED. Aiven no se ha conectado.

## 4. Completar entregables de la práctica

- [x] TASK-16 Inicializar el repositorio Git local y verificar que `.env`, dependencias y artefactos generados quedan excluidos antes de registrar el proyecto. Depende de TASK-01–14.
- [x] TASK-17 Añadir al diseño un diagrama Mermaid C4 Container y enlazarlo desde el README. Depende de TASK-04–09.
- [x] TASK-18 Crear una skill reutilizable propia y documentar responsabilidades, permisos y punto de intervención de los perfiles de calidad y pruebas ya definidos. Depende de TASK-01–14.
- [x] TASK-19 Documentar un caso Human-in-the-Loop verificable a partir de una recomendación revisora y la decisión explícita de la estudiante. Depende de TASK-18.
- [x] TASK-20 Investigar y documentar observabilidad de tokens/costes, gestión de contexto/memoria y orquestación; separar mediciones disponibles, datos no observables y recomendaciones. Depende de TASK-18.
- [x] TASK-21 Analizar al menos tres mutantes supervivientes del informe PIT y proponer pruebas que los detectarían; implementar solo pruebas justificadas por requisitos aprobados. Depende de TASK-10–13.
- [x] TASK-22 Crear y ejecutar una colección Postman contra la API local para CRUD, validaciones, conflictos y recursos inexistentes; conservar salida reproducible. Depende de TASK-09–14.
- [x] TASK-23 Crear una matriz de conformidad que relacione requisitos OpenSpec con implementación y evidencias unitarias, integración, API y E2E; redactar la memoria técnica enlazando artefactos. Matriz y memoria completas, con la evidencia Sonar de TASK-15. Depende de TASK-15–22.
- [x] TASK-24 Ejecutar validación estricta OpenSpec y comprobaciones pertinentes; revisar cambios y límites antes de cerrar las tareas locales. 2026-12-11: `openspec validate --all --strict` pasó (1/1) y `mvn -B -ntp test` pasó (37 pruebas, 0 fallos) contra PostgreSQL 17 local. Depende de TASK-16–23.
