# Frontend Angular

Aplicación standalone Angular 22 para los flujos aprobados de libros, prestatarios y préstamos. Los servicios tipados consumen el contrato REST del backend; la interfaz no incorpora vencimientos, multas, copias, autenticación ni operaciones de préstamo fuera de alcance.

## Requisitos

- Node.js 24.x y npm 11.x.
- PostgreSQL local del `compose.yaml` raíz y backend Spring Boot disponibles para pruebas integrales.
- Chromium de Playwright instalado para ejecutar las pruebas de navegador.

La URL REST predeterminada es `http://localhost:8080/api`. Angular solicita `/api` en el mismo origen y `proxy.conf.json` reenvía esas peticiones a `http://localhost:8080`, evitando CORS durante desarrollo. `src/app/core/api-config.ts` contiene la ruta base no secreta. En un despliegue, el servidor que aloje Angular debe publicar o reenviar `/api` al backend.

## Arranque local

Desde la raíz del proyecto, inicia PostgreSQL desechable:

```sh
docker compose up -d database
```

En otra terminal, inicia la API:

```sh
cd backend
mvn spring-boot:run
```

En otra terminal, instala dependencias y arranca Angular:

```sh
cd frontend
npm install
npm start -- --host 127.0.0.1
```

Abre `http://127.0.0.1:4200`. El proyecto no lee ni expone `.env` al navegador. No se requieren credenciales de Aiven para este desarrollo local.

## Comprobaciones

Desde `frontend/`:

```sh
npm run lint
npm test -- --watch=false
npm run build
npm run e2e:install
npm run e2e
```

Las pruebas Playwright arrancan el servidor Angular automáticamente, pero necesitan que PostgreSQL y el backend estén ya en ejecución. Crean registros con identificadores de prueba únicos; los préstamos de prueba se conservan como historial conforme al contrato. La suite no simula Aiven ni acredita persistencia en ese servicio.
