## Contexto

El repositorio contiene una aplicación nueva de gestión de biblioteca. Angular/TypeScript consumirá una API REST Spring Boot; Spring Data JPA/Hibernate accederá a PostgreSQL. Aiven es el destino persistente y un contenedor PostgreSQL local con datos en `tmpfs` sirve como entorno de desarrollo desechable. Docker forma parte del stack solicitado.

## Objetivos y no objetivos

**Objetivos**
- Especificar CRUD de libros y prestatarios, préstamo/devolución e historial persistente.
- Acordar datos obligatorios, ISBN/correo únicos, validaciones y errores observables.
- Preparar tareas futuras pequeñas con dependencias y trazabilidad.

**No objetivos**
- Modelar copias físicas, vencimientos, atrasos, multas, reservas, notificaciones, autenticación o contacto adicional.
- Afirmar que requisitos o pruebas están verificados.

## Decisiones

1. **Arquitectura por capas.** Angular llama endpoints REST/JSON de Spring Boot; controladores delegan en servicios y repositorios JPA/Hibernate persisten en PostgreSQL.
2. **Persistencia — DESIGN-02.** PostgreSQL de Aiven con URL, usuario y contraseña por variables de entorno; no se versionan credenciales. Véase [ADR-001](../../../docs/adr/ADR-001-postgresql-aiven.md).
3. **Modelo de catálogo — DESIGN-03.** Un registro por título/edición, identificado por ISBN, sin representar copias físicas. Libro: id generado; ISBN, título, autor y año obligatorios; editorial opcional. ISBN normalizado quitando espacios/guiones, patrón ISBN-10 o ISBN-13 básico, sin checksum. Véase [CAT-REQ-01–02](specs/catalogo-libros/spec.md).
4. **Prestatarios — DESIGN-04.** Id generado, nombre completo y correo obligatorios; se recortan espacios exteriores y se compara el correo sin distinguir mayúsculas; se valida formato básico. No se almacena teléfono ni contacto extra.
5. **Historial — DESIGN-05.** Cada operación de préstamo se conserva al devolver, con fecha de calendario generada por el sistema al prestar y devolver. Una devolución repetida se rechaza con 409 y conserva la fecha original. No hay vencimientos ni multas. Los préstamos mantienen referencias al libro y prestatario, sin instantáneas; cambios posteriores se reflejan en la consulta del historial. Véase [ADR-002](../../../docs/adr/ADR-002-historial-prestamos.md).
6. **Borrado — DESIGN-06.** Se rechaza el borrado físico de libro o prestatario con cualquier préstamo asociado, activo o devuelto. No se modifica ni elimina ese historial.
7. **Errores — DESIGN-07.** API: 400 validación, 404 recurso inexistente y 409 duplicado/conflicto de negocio; JSON homogéneo con `message` y `field` cuando aplique.
8. **Préstamos activos — DESIGN-08.** Se permite como máximo un préstamo activo por registro del catálogo; el modelo no representa copias físicas.
9. **Base local desechable — DESIGN-09.** Para desarrollar sin Aiven, se ejecuta PostgreSQL en Docker con almacenamiento temporal en memoria. H2 se descarta para evitar diferencias de dialecto y restricciones. Véase [ADR-001](../../../docs/adr/ADR-001-postgresql-aiven.md).

## Modelo de datos lógico

- **Libro:** id generado, ISBN, título, autor, año de publicación, editorial opcional. Un registro equivale a un título/edición, no a una copia. ISBN único después de quitar espacios y guiones; patrón básico: ISBN-10 de nueve dígitos y dígito o `X`, o ISBN-13 de trece dígitos; sin checksum.
- **Prestatario:** id generado, nombre completo, correo; correo con formato básico, recortado y comparado sin distinguir mayúsculas. Teléfono/contacto adicional fuera de alcance.
- **Préstamo:** registro persistente asociado a un libro y prestatario; guarda fecha de calendario generada al prestar y fecha de calendario generada al devolver. Los devueltos se conservan y muestran los datos actuales relacionados, sin instantáneas. No hay vencimiento.
- El borrado físico de libro/prestatario se rechaza con historial activo o devuelto. El historial conserva referencias y refleja los datos actuales, sin instantáneas.
- Se permite como máximo un préstamo activo por registro de catálogo, que representa un título/edición y no modela copias físicas.

## Organización prevista

- `backend/`: raíz Maven; código agrupado por capacidad y responsabilidad.
- `frontend/`: Angular; `src/app/features/` para catálogo, prestatarios y préstamos.
- `docs/adr/` para decisiones arquitectónicas; `openspec/` conserva su estructura.
- Se preservan `.github/agents/`, `.github/copilot-instructions.md` y cualquier `.agents/`. Secretos locales excluidos del repositorio; no se escriben aquí.

## Diagrama C4 Container

El personal de biblioteca usa Angular, que consume la API REST/JSON de Spring Boot. La API aplica las reglas de negocio y persiste las entidades mediante Spring Data JPA/Hibernate en PostgreSQL. El mismo motor se usa en Docker local y en el destino Aiven configurado por entorno.

```mermaid
C4Container
    title Contenedores del sistema de gestión de biblioteca
    Person(personal, "Personal de biblioteca", "Gestiona el catálogo, prestatarios y préstamos.")
    System_Boundary(biblioteca, "Sistema de gestión de biblioteca") {
        Container(frontend, "Aplicación web", "Angular 22 / TypeScript", "Interfaz de catálogo y operaciones de préstamo.")
        Container(api, "API REST", "Java 21 / Spring Boot", "Validación, reglas de negocio y contratos JSON.")
        ContainerDb(database, "Base de datos", "PostgreSQL", "Persistencia de libros, prestatarios e historial.")
    }
    Rel(personal, frontend, "Usa", "HTTPS")
    Rel(frontend, api, "Solicita operaciones", "REST / JSON")
    Rel(api, database, "Lee y persiste", "Spring Data JPA / Hibernate")
```

## Riesgos y decisiones de implementación

- El modelo no representa copias físicas: ISBN identifica título/edición y cada registro permite un préstamo activo como máximo.
- Los datos actuales del libro o prestatario pueden diferir de los mostrados en un préstamo histórico; no se preservan instantáneas.
- `schema.sql` inicializa el esquema PostgreSQL y Hibernate valida el mapeo; el almacenamiento local en `tmpfs` no es persistente.
- La conexión a Aiven depende de red y credenciales locales proporcionadas por la estudiante.

## Plan de migración

No existe sistema anterior que migrar. Implementar por etapas y verificar comportamiento real, incluida persistencia PostgreSQL, antes de aceptar requisitos. El código inspeccionado no constituye evidencia de comportamiento.
