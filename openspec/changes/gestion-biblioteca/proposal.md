## Why

**PROP-01.** La práctica requiere una aplicación CRUD pequeña para gestionar libros, prestatarios y préstamos con persistencia en PostgreSQL. Esta propuesta registra las decisiones de producto confirmadas y las tareas de implementación.

## What Changes

- **CAT-REQ-01–03:** CRUD de libros con id generado y los campos ISBN, título, autor y año de publicación obligatorios; editorial opcional. El catálogo registra un título/edición por ISBN, no ejemplares físicos.
- **PRE-REQ-01–02:** CRUD de prestatarios con id generado, nombre completo y correo obligatorios; correo único después de normalizarlo. No se incluyen teléfono ni otros datos de contacto.
- **PREST-REQ-01–02:** alta y devolución de préstamos entre libro y prestatario, con fechas de préstamo/devolución e historial persistente. No hay vencimientos, atrasos ni multas.
- Validaciones y errores HTTP acordados; un borrado físico de libro o prestatario se rechaza si existe cualquier historial de préstamo asociado.
- Arquitectura prevista Java/Spring Boot/Maven, Angular/TypeScript, REST, JPA/Hibernate, PostgreSQL de Aiven y Docker. No se incluyen credenciales.

## Capabilities

### Nuevas capacidades
- `catalogo-libros`: CRUD y validación de ISBN.
- `prestatarios`: CRUD y validación de correo.
- `prestamos`: registrar, consultar, devolver y conservar el historial.

### Cambios en capacidades existentes
- Ninguno. No hay aplicación ni especificaciones principales preexistentes.

## Impact

- Artefactos afectados: tres especificaciones delta, diseño, tareas y ADR-001/ADR-002.
- Implementación futura prevista: aplicación Angular, API REST Spring Boot, PostgreSQL de Aiven y Docker.
- No se modifica código, manifiestos, `.env` ni infraestructura en esta revisión.
- La estudiante aprobó la estructura y las reglas OpenSpec actualizadas; la implementación puede comenzar según las tareas pendientes.

## Decisiones confirmadas

- Un registro de catálogo representa un **título/edición identificado por ISBN**; no representa ni cuenta copias físicas.
- ISBN: se eliminan espacios y guiones para validarlo y comparar unicidad; se acepta ISBN-10 de nueve dígitos más dígito o `X`, o ISBN-13 de trece dígitos. No se calcula checksum.
- Prestatario: nombre completo y correo obligatorios; unicidad de correo tras normalización; sin teléfono ni contacto adicional.
- Los préstamos devueltos se conservan. Se registra fecha de préstamo y, al devolver, fecha de devolución.
- Borrar físicamente un libro o prestatario con cualquier préstamo asociado (activo o devuelto) se rechaza.
- Errores API: 400 para validación, 404 para recurso inexistente y 409 para duplicado o conflicto de regla de negocio. Respuesta JSON homogénea con `message` y `field` cuando corresponda.
- PostgreSQL de Aiven sigue siendo el almacén acordado; solo se usan marcadores/variables de entorno, nunca credenciales versionadas.

## Decisiones finales confirmadas

- Como no se modelan copias físicas, cada registro del catálogo admite como máximo un préstamo activo.
- Las fechas son de calendario y las genera el sistema al prestar y devolver; no hay vencimiento.
- El historial conserva referencias a los datos actuales del libro y prestatario, sin instantáneas; los cambios posteriores se reflejan al consultar el historial.
- El correo se valida con formato básico; se recortan espacios exteriores y se compara sin distinguir mayúsculas.

## Fuera de alcance

Copias físicas, vencimientos, atrasos, multas, reservas, notificaciones, autenticación y datos de contacto adicionales. No se decide política de vencimiento ni se inventa una regla de corrección de historial.
