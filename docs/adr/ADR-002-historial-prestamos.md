# ADR-002: Conservar cada préstamo como historial

- **Estado:** Aceptado
- **Decisores:** Persona estudiante para conservar préstamos devueltos
- **Trazabilidad:** PREST-REQ-01–02, PREST-ACC-04–06, CAT-REQ-03, PRE-ACC-06, DESIGN-05–08

## Contexto

La estudiante confirmó que los préstamos devueltos deben conservarse con fecha de préstamo y fecha de devolución. El catálogo representa un título/edición por ISBN, no copias físicas; admite como máximo un préstamo activo por registro. También decidió rechazar el borrado físico de un libro o prestatario con cualquier préstamo asociado, activo o devuelto.

## Decisión

Cada operación de préstamo es un registro persistente asociado con un libro y un prestatario. Generar fechas de calendario al prestar y devolver; mantener el registro consultable sin vencimiento, atrasos ni multas. El historial conserva referencias a los datos actuales del libro y prestatario, sin instantáneas. Cada registro de catálogo admite como máximo un préstamo activo.

## Consecuencias

- El historial conserva vínculos con libro y prestatario; no se permite su borrado físico mientras haya préstamos.
- El borrado de libros/prestatarios con cualquier historial responde como conflicto de negocio (409).
- Los cambios posteriores a los datos del libro o prestatario se reflejan al consultar sus préstamos históricos.
- No se fija esquema físico ni mecanismo de migración en este ADR.

## Alternativas consideradas

- **Eliminar el préstamo al devolverlo:** rechazado; contradice la conservación acordada.
- **Guardar solo el estado actual en libro/prestatario:** insuficiente para conservar cada operación pasada.
- **Mantener estado actual e historial duplicado:** no justificado por los requisitos; añade sincronización.
