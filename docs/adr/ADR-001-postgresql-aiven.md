# ADR-001: PostgreSQL en Aiven como persistencia

- **Estado:** Aceptado
- **Fecha:** 2026-12-09
- **Decisores:** Persona estudiante
- **Trazabilidad:** PROP-01, DESIGN-02, TASK-05, TASK-13

## Contexto

La práctica exige persistencia real en PostgreSQL y la estudiante eligió Aiven como servicio persistente. Para continuar el desarrollo sin depender de su disponibilidad, la estudiante solicitó una alternativa local desechable.

## Decisión

Usar PostgreSQL de Aiven como destino persistente y Spring Data JPA/Hibernate como acceso. Para desarrollo local, usar PostgreSQL en Docker con el directorio de datos montado en `tmpfs`; `.env` apunta al servicio local y sus datos desaparecen al retirar el contenedor. Spring Boot puede importar la configuración local; las credenciales de Aiven se proporcionan mediante variables de entorno y su URL requiere `sslmode=require`. No guardar credenciales reales en archivos versionados.

## Consecuencias

- Libros, prestatarios y préstamos usan el mismo motor PostgreSQL en local y en Aiven; la base local es desechable y no sustituye el destino persistente.
- Las pruebas de persistencia pueden ejecutarse contra el contenedor local sin credenciales Aiven.
- Conectividad, TLS/SSL, disponibilidad y credenciales son dependencias operativas.
- El esquema inicial se crea desde `backend/src/main/resources/schema.sql` y Hibernate lo valida con `ddl-auto=validate`; los cambios de esquema futuros deben mantener coherencia con las especificaciones aprobadas.

## Alternativas consideradas

- **H2 en memoria:** no escogida porque no es PostgreSQL y no valida el esquema ni las restricciones del motor requerido.
- **PostgreSQL local persistente:** no escogida para uso normal; el contenedor local usa `tmpfs` para que su estado sea desechable.
- **Otro servicio administrado:** no seleccionado.
