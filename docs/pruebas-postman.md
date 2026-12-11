# Verificación de la API con Postman/Newman

La colección `postman/biblioteca-api.postman_collection.json` recorre las rutas REST y reglas acordadas en OpenSpec. Incluye creación, lectura, actualización y borrado con/sin historial de libros y prestatarios; ISBN/correo inválidos y duplicados normalizados; préstamo, devolución, conflicto por préstamo activo, devolución repetida y recurso inexistente.

## Reproducir en local

Requiere Docker Desktop con el servicio `database` disponible y Newman instalado:

1. Desde la raíz, iniciar PostgreSQL local: `docker compose up -d database`.
2. En una terminal, iniciar la API:

   ```powershell
   Set-Location backend
   mvn -B -ntp spring-boot:run "-Dspring-boot.run.arguments=--server.port=18080"
   ```

3. En otra terminal desde la raíz, ejecutar la colección:

   ```powershell
   newman run postman\biblioteca-api.postman_collection.json --env-var "baseUrl=http://localhost:18080"
   ```

4. Detener la API con `Ctrl+C`. El contenedor local usa el almacenamiento efímero documentado en [ADR-001](adr/ADR-001-postgresql-aiven.md).

La colección genera sufijos únicos por ejecución. Cada ejecución completa crea un libro, un prestatario y un préstamo devuelto que se conservan: el requisito de historial impide borrar esos registros. Los elementos temporales sin historial sí se eliminan. La base local está en `tmpfs`; no borrar datos de otra instancia para limpiar resultados.

## Ejecución observada

El 2026-12-10 se ejecutó Newman 6.2.3 contra la API local en `http://localhost:18080`, conectada a PostgreSQL 17.12 en Docker. Resultado: 22 solicitudes, 22 scripts de prueba, un script previo y 32 aserciones; cero fallos. Duración total observada: 2,9 s. Cubre los casos enumerados arriba.

La primera ejecución de desarrollo evidenció que la validación del correo rechazaba espacios exteriores antes de normalizar. Se ajustó `PrestatarioRequest` para normalizar antes de validar, de acuerdo con PRE-REQ-01, y se añadió una prueba de controlador. La ejecución final confirmó aceptación y normalización de ese correo, además del conflicto 409 para un correo equivalente ya registrado. Newman mostró un aviso deprecado de Node (`fs.F_OK`), no relacionado con los resultados de la colección.
