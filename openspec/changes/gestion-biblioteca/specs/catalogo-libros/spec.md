# Especificación: catálogo de libros

## ADDED Requirements

### Requirement: CAT-REQ-01 — Mantener libros del catálogo

El sistema SHALL permitir crear, consultar, actualizar y solicitar la eliminación de libros. Cada libro tiene id generado e ISBN, título, autor y año de publicación obligatorios; editorial es opcional. Un registro representa un título/edición por ISBN, no múltiples copias.

#### Scenario: CAT-ACC-01 — Crear libro válido
- **Given** datos completos con ISBN único conforme al formato acordado
- **When** la persona usuaria registra el libro
- **Then** se persiste y puede recuperarse por el id generado

#### Scenario: CAT-ACC-02 — Consultar y actualizar
- **Given** que existe un libro
- **When** se consulta por id o se actualiza con valores válidos
- **Then** se devuelven sus datos persistidos y la actualización conserva el mismo id

#### Scenario: CAT-ACC-03 — Rechazar libro incompleto
- **Given** que falta ISBN, título, autor o año de publicación
- **When** se crea o actualiza el libro
- **Then** se responde 400 con JSON homogéneo `message` y `field` cuando corresponda, sin persistir cambios

#### Scenario: CAT-ACC-04 — Consultar libro inexistente
- **Given** que el id solicitado no existe
- **When** se consulta o actualiza ese libro
- **Then** se responde 404 con un mensaje JSON y no se modifica ningún dato

### Requirement: CAT-REQ-02 — Validar ISBN

El sistema SHALL eliminar espacios y guiones para validar y comparar ISBN; SHALL aceptar ISBN-10 con nueve dígitos seguidos de un dígito o `X`, o ISBN-13 con trece dígitos. No SHALL calcular ni validar checksum. El ISBN normalizado SHALL ser único en el catálogo.

#### Scenario: CAT-ACC-05 — Rechazar sintaxis ISBN inválida
- **Given** que el ISBN no cumple ninguno de los dos patrones aceptados
- **When** se crea o actualiza el libro
- **Then** se responde 400 con `field` del ISBN y no se persiste el cambio

#### Scenario: CAT-ACC-06 — Rechazar ISBN duplicado normalizado
- **Given** que ya existe un ISBN equivalente tras quitar espacios y guiones
- **When** se intenta crear o actualizar otro libro con ese ISBN
- **Then** se responde 409 con mensaje de conflicto y se conservan los datos existentes

### Requirement: CAT-REQ-03 — Proteger libros con historial

El sistema SHALL rechazar el borrado físico de un libro si existe cualquier préstamo asociado, activo o devuelto. Si no tiene historial, se puede eliminar.

#### Scenario: CAT-ACC-07 — Eliminar libro sin historial
- **Given** que existe un libro sin préstamos asociados
- **When** se solicita eliminarlo
- **Then** deja de aparecer en las consultas del catálogo

#### Scenario: CAT-ACC-08 — Rechazar borrado con préstamo activo o devuelto
- **Given** que el libro tiene al menos un préstamo activo o devuelto
- **When** se solicita su eliminación física
- **Then** se responde 409, se informa el conflicto y se conservan libro y préstamos

