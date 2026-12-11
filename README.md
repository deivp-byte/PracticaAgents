# Sistema de gestión de biblioteca

Proyecto académico de gestión de biblioteca. La estructura y las reglas OpenSpec están aprobadas; desarrolla la aplicación de forma incremental siguiendo las tareas y no marques requisitos como completos sin evidencia.

## Estructura del repositorio

```text
.
├── backend/                 API Java / Spring Boot / Maven
│   └── src/
│       ├── main/java/       Código organizado por capacidad de dominio
│       ├── main/resources/  Configuración y recursos de la API
│       ├── test/java/       Pruebas JUnit 5
│       └── test/resources/  Recursos de pruebas
├── frontend/                Aplicación Angular / TypeScript
│   ├── e2e/                 Pruebas Playwright
│   └── src/
│       ├── app/core/        Servicios e integración compartidos
│       ├── app/shared/      Componentes reutilizables
│       ├── app/features/    catalogo-libros, prestatarios y prestamos
│       └── assets/          Recursos estáticos
├── docs/adr/                Decisiones de arquitectura
├── openspec/                Configuración, especificaciones y cambios
├── .agents/skills/          Workflows OpenSpec generados por el CLI
├── .github/                 Instrucciones y perfiles de agentes del proyecto
├── .env                     Configuración local, ignorada por Git
└── .env.example             Plantilla sin credenciales
```

El backend Maven/Spring Boot incluye persistencia JPA, servicios y API REST; el frontend Angular ofrece operaciones accesibles para libros, prestatarios y préstamos. Mantén cada capacidad en su área y evita capas o carpetas compartidas que no tengan un uso real. Los archivos bajo `.agents/skills/` los administra OpenSpec; no reorganizarlos manualmente. Conserva `.github/agents/` y `.github/copilot-instructions.md`.

## Configuración local

`.env` configura un PostgreSQL local desechable en Docker con su directorio de datos en memoria; ejecuta `docker compose up -d database` desde la raíz y `docker compose down` al terminar. Spring Boot importa ese archivo al iniciar desde `backend/`. Para conectar Aiven, usa los marcadores de `.env.example` como variables del proceso; conserva `sslmode=require` y no copies credenciales reales a archivos versionados.

## Flujo de trabajo

1. Implementar las tareas pendientes de `openspec/changes/gestion-biblioteca/tasks.md` en orden de dependencia. TASK-01–24 están completadas.
2. Mantener el código y los contratos alineados con las especificaciones aprobadas.
3. Ejecutar y documentar las comprobaciones correspondientes; no declarar resultados antes de observarlos.

El diseño OpenSpec contiene el [diagrama C4 Container](openspec/changes/gestion-biblioteca/design.md#diagrama-c4-container). El proyecto está inicializado como repositorio Git local; `.env` permanece ignorado. Las suites Maven y Playwright, el lint Angular, el build y PIT pasan contra PostgreSQL 17 local. La práctica requiere PostgreSQL, no una instancia Aiven específica; Aiven no se ha conectado. La instancia SonarQube aislada está operativa en `127.0.0.1:9001`; los análisis baseline y final pasaron el Quality Gate. Véase [instrucciones SonarQube local](docs/sonarqube-local.md).

## Evidencias de la práctica

- [Investigación aplicada de tokens, contexto, memoria y orquestación](docs/investigacion-agentes.md)
- [Análisis de supervivientes PIT](docs/analisis-mutantes-pit.md)
- [Pruebas de API con Postman/Newman](docs/pruebas-postman.md)
- [Instancia SonarQube local aislada](docs/sonarqube-local.md)
- [Matriz de conformidad](docs/matriz-conformidad.md)
- [Memoria técnica](docs/memoria-tecnica.md)
