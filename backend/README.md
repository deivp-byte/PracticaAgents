# Backend

Proyecto Maven Java/Spring Boot. Usa las rutas convencionales `src/main/java`, `src/main/resources`, `src/test/java` y `src/test/resources`; agrupa las clases por capacidad de dominio y mantén claras las responsabilidades de API, aplicación y persistencia. La API REST expone las operaciones de libros, prestatarios y préstamos descritas abajo.

## Configuración y comprobaciones

La configuración local de `.env` apunta a un PostgreSQL desechable en Docker. Desde la raíz del proyecto, ejecuta `docker compose up -d database`; el directorio de datos del contenedor usa `tmpfs`, por lo que `docker compose down` elimina los datos. Desde esta carpeta, `mvn spring-boot:run` importa `../.env` y conecta al puerto local configurado.

Para usar Aiven, define `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` y `SPRING_DATASOURCE_PASSWORD` en el entorno del proceso, con `sslmode=require` en la URL. La plantilla `.env.example` contiene los nombres y marcadores de Aiven; no copies credenciales reales a archivos versionados.

Antes de probar, ejecuta `docker compose up -d database` desde la raíz. Desde esta carpeta, `mvn -B -ntp clean test` ejecuta pruebas unitarias y de integración contra PostgreSQL. En el arranque, `schema.sql` crea las tablas e índices que faltan; Hibernate valida el mapeo con `ddl-auto=validate`.

`schema.sql` es el esquema inicial idempotente para bases nuevas; `CREATE TABLE IF NOT EXISTS` no migra tablas existentes. Antes de cambiar el esquema persistente de Aiven se deberá aprobar y añadir una estrategia de migraciones versionadas.

Las especificaciones OpenSpec están aprobadas. Implementa las tareas del backend de forma incremental, justifica las dependencias nuevas y conserva los contratos definidos en las especificaciones.

## API REST

Las respuestas y solicitudes usan JSON. Los libros y prestatarios tienen operaciones CRUD:

| Método | Ruta | Acción |
|---|---|---|
| `GET`, `POST` | `/api/libros` | Listar y crear libros |
| `GET`, `PUT`, `DELETE` | `/api/libros/{id}` | Consultar, actualizar y eliminar un libro |
| `GET`, `POST` | `/api/prestatarios` | Listar y crear prestatarios |
| `GET`, `PUT`, `DELETE` | `/api/prestatarios/{id}` | Consultar, actualizar y eliminar un prestatario |
| `GET`, `POST` | `/api/prestamos` | Listar y crear préstamos |
| `GET` | `/api/prestamos/{id}` | Consultar un préstamo |
| `POST` | `/api/prestamos/{id}/devolucion` | Registrar su devolución |

Un libro recibe `isbn`, `titulo`, `autor`, `anioPublicacion` y `editorial` (opcional). Un prestatario recibe `nombreCompleto` y `correo`. Para crear un préstamo se envían `libroId` y `prestatarioId`; su respuesta anida los datos actuales del libro y del prestatario asociados. Crear devuelve `201`, borrar correctamente devuelve `204`.

Los errores tienen JSON homogéneo: `{"message":"..."}` y, para validaciones de campos, `{"message":"...","field":"isbn"}`. Se usan `400` para validación, `404` para recursos o referencias inexistentes y `409` para duplicados y conflictos de negocio. Una segunda devolución responde `409` y conserva la fecha original.
