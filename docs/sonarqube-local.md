# SonarQube local aislado

Esta instancia es independiente del SonarQube del proyecto `enginering` (puerto 9000), de PostgreSQL de la aplicación y del contenedor histórico `sonarqube`. Utiliza exclusivamente `127.0.0.1:9001`, una base PostgreSQL propia sin puerto publicado, una red Compose dedicada y volúmenes persistentes con prefijo `practicaagents-sonarqube`.

## Versiones y requisitos

- SonarQube Community Build `26.12.0.136340`, fijado por versión y digest de imagen.
- PostgreSQL `17.12-alpine`, fijado por versión y digest. La [documentación de Community Build](https://docs.sonarsource.com/sonarqube-community-build/server-installation/installing-the-database) soporta PostgreSQL 15–18 desde Community Build 26.8.
- La [guía de requisitos del servidor](https://docs.sonarsource.com/sonarqube-community-build/server-installation/server-host-requirements) recomienda para una instancia pequeña 4 GB de RAM como mínimo inicial, 8 GB recomendados y 2 núcleos; estima 30 GB de disco. El Docker Engine observado dispone de 15.5 GiB y 12 CPU; el disco C: tenía 419.1 GiB libres.
- Elasticsearch requiere en el host `vm.max_map_count >= 524288`, `fs.file-max >= 131072`, al menos 131072 descriptores por proceso y 8192 hilos. La última verificación comunicada por la coordinadora confirmó `vm.max_map_count=524288` en el host WSL `docker-desktop`, cumpliendo el umbral. Esta modificación aplica al runtime actual, pero puede perderse al reiniciar Docker/WSL; no se ha configurado persistencia en `.wslconfig` ni en el host. No cambies el sysctl global sin autorización.

## Inicialización local

1. Copia `infra/sonarqube/.env.example` a `infra/sonarqube/.env` y define `SONAR_DB_PASSWORD` con un valor aleatorio local. Ese archivo está ignorado por Git; no compartas ni registres su contenido.
2. Desde la raíz del repositorio, valida y arranca solo este proyecto:

   ```powershell
   docker compose --env-file infra/sonarqube/.env -f infra/sonarqube/compose.yaml config
   docker compose --env-file infra/sonarqube/.env -f infra/sonarqube/compose.yaml up -d
   ```

3. Consulta el estado y los logs:

   ```powershell
   docker compose --env-file infra/sonarqube/.env -f infra/sonarqube/compose.yaml ps
   docker compose --env-file infra/sonarqube/.env -f infra/sonarqube/compose.yaml logs --tail 100 sonarqube
   ```

4. Abre `http://127.0.0.1:9001` y completa el primer inicio de sesión en la interfaz. Introduce las credenciales solo allí; no se documentan ni guardan en este repositorio.
5. Para análisis, inicia sesión con una identidad autorizada y crea desde la interfaz un token dedicado a análisis con acceso al proyecto correspondiente. No pegues el token en el chat; guárdalo en `SONAR_TOKEN` dentro del ignorado `infra/sonarqube/.env`. No concedas privilegios administrativos globales para este fin.

No ejecutar `docker compose down -v`: eliminaría los datos persistentes de esta instancia. `docker compose down` detiene el proyecto sin borrar los volúmenes. No se altera ni se detiene ningún otro proyecto Docker.

## Estado comprobado de esta instancia

- `docker compose ... config --quiet` validó la configuración.
- `docker compose ... up -d` levantó la base de datos como `healthy` y el servidor como `operational`.
- `GET http://127.0.0.1:9001/api/server/version` devolvió HTTP 200 y versión `26.12.0.136340`; `GET /api/system/status` devolvió `UP`.
- El puerto está publicado solo como `127.0.0.1:9001->9000/tcp`. La base de datos no publica puerto al host.
- Los contenedores usan volúmenes `practicaagents-sonarqube-database`, `-data`, `-extensions`, `-logs` y `-temp`. La instancia anterior `enginering` permanece en 9000 con sus volúmenes propios.
- La primera configuración con una red Compose marcada `internal` impidió el acceso desde el host y no resolvía el alias de DB; se corrigió a una red dedicada con alias explícitos y se comprobó el DNS `database` y la disponibilidad final. No se alteró el Compose ni el estado de `enginering`.
- La instancia llegó a `UP` antes de que se aumentara el límite del host. La coordinadora confirmó posteriormente el valor actualizado y verificado de `524288`; este valor puede perderse al reiniciar Docker/WSL.

La persona responsable generó desde la UI un token de proyecto para `practicaagents-biblioteca`; se guarda como `SONAR_TOKEN` en el `.env` ignorado y `/api/authentication/validate` devolvió `valid:true`.

## Baseline y análisis final

La revisión base aprobada es `73f750cac69e215d6e26fe96bc205a97fda2e712`. Es una revisión de código, no un análisis Sonar existente. Ejecutar ambos análisis requerirá autenticación autorizada y la misma versión/configuración del scanner; el análisis final debe corresponder al árbol de trabajo final.

## Resultados baseline y final (2026-12-11)

Mismo comando para ambos análisis, desde `backend/` (el token se lee de la variable de entorno `SONAR_TOKEN`, nunca de la línea de comandos):

```bash
export SONAR_TOKEN=$(grep '^SONAR_TOKEN=' ../infra/sonarqube/.env | cut -d= -f2-)
mvn -B -ntp -DskipTests clean verify org.sonarsource.scanner.maven:sonar-maven-plugin:sonar \
  -Dsonar.host.url=http://127.0.0.1:9001 -Dsonar.projectKey=practicaagents-biblioteca \
  "-Dsonar.projectName=PracticaAgents - Biblioteca" -Dsonar.projectVersion=<baseline|final> \
  -Dsonar.qualitygate.wait=true
```

- Baseline: worktree temporal de `73f750cac69e215d6e26fe96bc205a97fda2e712`, `projectVersion=baseline`, tarea CE `9c154824-97a3-4d0c-bd7d-8445e91ecec7`. Después se eliminó el worktree.
- Final: árbol de trabajo actual, con cambios sin commit, `projectVersion=final`, tarea CE `95956ff0-0c7e-4609-925d-2c995e60094b`. Tras corregir la regex se repitió el final (tarea CE `97ad3e6e-6b66-46f3-add1-bbf60c2d8843`); la columna Final refleja esta última ejecución.
- Alcance: backend Java (`src/main/java`), con análisis de texto y secretos sobre 32 ficheros. El frontend Angular no se incluyó; tiene su propio lint, sus tests unitarios y Playwright.

| Métrica | Baseline | Final |
|---|---|---|
| Quality Gate | PASSED (OK) | PASSED (OK) |
| Bugs | 0 | 0 |
| Vulnerabilidades | 0 | 0 |
| Security hotspots | 0 | 0 |
| Code smells | 2 | 0 |
| Duplicación | 0,0 % | 0,0 % |
| Ratings fiabilidad / seguridad / mantenibilidad | A / A / A | A / A / A |
| Líneas de código (ncloc) | 884 | 887 |
| Cobertura | 0,0 % | 0,0 % |

La cobertura sale en 0 % porque el análisis se ejecuta con `-DskipTests` (los tests necesitan PostgreSQL) y el proyecto no genera informe JaCoCo. La cobertura real está documentada en JUnit (37 pruebas) y PIT (cobertura de líneas mutadas 87 %).

Issues del baseline, los dos corregidos en el final:

- `java:S8786` (MAJOR) en `PrestatarioRequest.java:12` y en `Prestatario.java:32`: la regex de correo `^[^\s@]+@[^\s@]+\.[^\s@]+$` tenía rendimiento superlineal por backtracking.

Corrección: `^[^\s@]++@[^\s@.]++\.[^\s@]++$`, con cuantificadores posesivos y la primera etiqueta del dominio sin puntos. Se probó antes `^[^\s@]+@[^\s@.]+(\.[^\s@.]+)+$`, pero Sonar la marcó como `java:S5998`, porque una repetición de grupo puede provocar desbordamiento de pila, y el Quality Gate falló (`new_violations=2`). Con la versión posesiva el análisis final tiene 0 issues y Quality Gate PASSED, y las 37 pruebas JUnit siguen pasando. Cambio de comportamiento: se rechazan dominios cuya primera etiqueta va seguida de dos puntos, como `a@b..c`, que `@Email` ya rechazaba.
