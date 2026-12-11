# Especificación: prestatarios

## ADDED Requirements

### Requirement: PRE-REQ-01 — Gestionar prestatarios

El sistema SHALL permitir crear, consultar, actualizar y solicitar la eliminación de prestatarios. Cada prestatario tiene id generado, nombre completo y correo electrónico obligatorios. No se almacenan teléfono ni otros datos de contacto. El correo SHALL cumplir un formato básico; se normaliza recortando espacios exteriores y comparando sin distinguir mayúsculas, y SHALL ser único tras normalizarlo.

#### Scenario: PRE-ACC-01 — Registrar y recuperar prestatario
- **Given** un nombre completo y correo informados y no duplicados
- **When** la persona usuaria registra y después consulta al prestatario
- **Then** se devuelven los datos persistidos asociados al mismo id generado

#### Scenario: PRE-ACC-02 — Rechazar datos obligatorios ausentes
- **Given** que falta el nombre completo o correo
- **When** se crea o actualiza un prestatario
- **Then** se responde 400 con JSON homogéneo `message` y `field` cuando corresponda, sin persistir cambios

#### Scenario: PRE-ACC-03 — Actualizar prestatario
- **Given** que existe un prestatario
- **When** se actualiza con datos válidos
- **Then** la consulta posterior refleja los datos nuevos sin cambiar el id

#### Scenario: PRE-ACC-04 — Rechazar correo normalizado duplicado
- **Given** que otro prestatario tiene el mismo correo tras normalización
- **When** se intenta registrar o actualizar con ese correo
- **Then** se responde 409 y no se modifican los registros existentes

#### Scenario: PRE-ACC-05 — Informar prestatario inexistente
- **Given** que el id solicitado no existe
- **When** se consulta o modifica ese prestatario
- **Then** se responde 404 y no se crea ni modifica ningún registro

#### Scenario: PRE-ACC-06 — Proteger prestatario con historial
- **Given** que el prestatario tiene cualquier préstamo asociado, activo o devuelto
- **When** se solicita su eliminación física
- **Then** se responde 409 y se conservan prestatario y préstamos

#### Scenario: PRE-ACC-07 — Eliminar prestatario sin historial
- **Given** que existe un prestatario sin préstamos asociados
- **When** se solicita su eliminación
- **Then** deja de aparecer en las consultas de prestatarios

#### Scenario: PRE-ACC-08 — Rechazar correo con formato inválido
- **Given** que el correo no cumple el formato básico acordado
- **When** se crea o actualiza un prestatario
- **Then** se responde 400 con el campo del correo y no se persiste el cambio

### Requirement: PRE-REQ-02 — Validar referencia de prestatario

El sistema SHALL exigir que el prestatario asociado a un préstamo exista. Una referencia inexistente SHALL rechazarse sin crear préstamo.

#### Scenario: PRE-ACC-09 — Rechazar referencia inexistente
- **Given** que el identificador de prestatario no corresponde a un registro persistido
- **When** se solicita crear un préstamo
- **Then** se responde 404, se identifica la referencia ausente y no se persiste el préstamo

