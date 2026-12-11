# Especificación: préstamos

## ADDED Requirements

### Requirement: PREST-REQ-01 — Registrar préstamos y devoluciones

El sistema SHALL permitir registrar un préstamo relacionado con un libro y un prestatario existentes, consultarlo y registrar su devolución. El sistema genera una fecha de calendario al prestar y otra al devolver. El préstamo devuelto permanece consultable como historial; la devolución no lo elimina. El historial conserva referencias a los datos actuales del libro y prestatario, sin instantáneas. No hay fecha de vencimiento ni reglas de retraso o multas.

#### Scenario: PREST-ACC-01 — Crear préstamo con referencias existentes
- **Given** que existen el libro y el prestatario indicados
- **When** se registra un préstamo válido
- **Then** el préstamo queda persistido con ambas referencias y la fecha de calendario generada por el sistema

#### Scenario: PREST-ACC-02 — Rechazar libro inexistente
- **Given** que el id de libro no existe
- **When** se solicita crear un préstamo
- **Then** se responde 404 y no se persiste el préstamo

#### Scenario: PREST-ACC-03 — Rechazar prestatario inexistente
- **Given** que el id de prestatario no existe
- **When** se solicita crear un préstamo
- **Then** se responde 404 y no se persiste el préstamo

#### Scenario: PREST-ACC-04 — Devolver y conservar historial
- **Given** que existe un préstamo activo
- **When** se registra su devolución
- **Then** el préstamo queda devuelto con fecha de calendario generada por el sistema, conserva sus referencias y sigue apareciendo en el historial

#### Scenario: PREST-ACC-05 — Consultar préstamo inexistente
- **Given** que el id de préstamo no existe
- **When** se consulta o intenta devolver ese préstamo
- **Then** se responde 404 y no se crea ni altera historial

### Requirement: PREST-REQ-02 — Validar reglas del préstamo

El sistema SHALL rechazar solicitudes con referencias inexistentes. Como cada registro del catálogo representa un título/edición y no se modelan copias físicas, SHALL permitir como máximo un préstamo activo por registro. Los conflictos duplicados o de reglas de negocio SHALL responder 409.

#### Scenario: PREST-ACC-06 — Rechazar segundo préstamo activo
- **Given** que el libro ya tiene un préstamo activo
- **When** se intenta registrar otro préstamo activo para el mismo libro
- **Then** se responde 409 y no se crea el nuevo préstamo

#### Scenario: PREST-ACC-07 — Rechazar una devolución repetida
- **Given** que el préstamo ya tiene fecha de devolución
- **When** se solicita devolverlo otra vez
- **Then** se responde 409 y se conserva la fecha de devolución original y el historial

