# Diagnóstico de acceso y baseline SonarQube

## Evidencia de la instancia anterior

- El registro de la ejecución anterior indica que el scanner abortó antes de analizar el código: `GET /api/plugins/installed` respondió `403 Insufficient privileges` durante la carga de analizadores. El registro dice que no se generó ni usó un token; no conserva respuesta ni log crudo.
- El servicio histórico `sonarqube` del proyecto `enginering` sigue publicado en `localhost:9000`; en una comprobación anterior `GET /api/server/version` devolvió `9.9.8.100196`. En una comprobación anterior sin autenticación, `GET /api/authentication/validate` informó `valid:false` y `GET /api/plugins/installed` respondió HTTP 401. Esto demuestra que aquella sesión no estaba autenticada, pero no identifica quién ni con qué contexto produjo el 403 histórico.
- No se encontró un informe de análisis previo, `report-task.txt` ni versión del scanner. La configuración del scanner no está definida en el repositorio. En el diagnóstico inicial, `SONAR_HOST_URL` y `SONAR_TOKEN` no estaban definidos en el entorno de ese proceso ni entre las claves del `.env` de raíz; tampoco existían `.scannerwork/report-task.txt` en la raíz o en `backend/`. La búsqueda de entonces en los logs Docker del servicio `sonarqube` de 9000 no devolvió coincidencias; la ausencia de coincidencias no demuestra que el servidor no conserve otros logs.
- El commit inicial real del repositorio es `73f750cac69e215d6e26fe96bc205a97fda2e712` (`chore: establish library practice repository`). Contiene el snapshot inicial del código, pero no tiene un análisis Sonar asociado. El árbol actual contiene cambios y archivos sin commit.

## Causa y autorización

El hecho confirmado es que el scanner de la ejecución histórica se detuvo antes de analizar tras un 403 en el endpoint. La prueba actual anónima obtiene 401 y la API informa que no hay autenticación válida; por ello, no se puede establecer si el 403 histórico correspondía a otra identidad, autenticación parcial, una política del servidor o un permiso específico del endpoint. Faltan la respuesta original, la identidad efectiva y la versión exacta del scanner. No se modificó configuración global ni se reintentó el análisis.

La documentación oficial de [tokens de SonarQube Server 2025.4](https://docs.sonarsource.com/sonarqube-server/2025.4/user-guide/managing-tokens) establece que un token de análisis de proyecto puede analizar el proyecto asociado cuando su creador tiene el permiso **Execute Analysis** en ese proyecto (o el permiso global equivalente). Para minimizar privilegios, la opción documentada es el permiso del proyecto. Esa página no establece qué autorización requiere `GET /api/plugins/installed`; por tanto, un administrador de SonarQube debe comprobar el acceso de la identidad del scanner a ese endpoint en la versión instalada. No hay evidencia que justifique conceder `Administer System` ni permisos globales.

Para desbloquearlo, una persona autorizada debe verificar la identidad del scanner, el acceso a `/api/plugins/installed` y el permiso `Execute Analysis` en el proyecto objetivo. Si se requiere un token, debe crearse y configurarse localmente como secreto, sin compartirlo en el chat ni versionarlo. La causa exacta del endpoint seguirá pendiente hasta tener esa verificación del servidor.

## Decisión pendiente de baseline

La estudiante confirmó como baseline el commit `73f750cac69e215d6e26fe96bc205a97fda2e712`. Es un snapshot auténtico de código, no una medición Sonar previa; no existe informe Sonar asociado. No se ejecutó baseline ni análisis final porque este proceso no tiene una identidad autenticada ni `SONAR_TOKEN` disponible. La comparación queda pendiente de una credencial autorizada, configuración y versión del scanner comunes, y una revisión final identificable del árbol actual.

## Próximos pasos

1. Hacer disponible localmente la autenticación autorizada para `http://localhost:9000` (por ejemplo, variables de entorno/secretos locales ignorados por Git), sin enviar el token por chat. La identidad debe tener `Execute Analysis` en el proyecto objetivo.
2. Si el scanner vuelve a fallar en `/api/plugins/installed`, una persona administradora verifica la identidad y el permiso mínimo para ese endpoint; no conceder permisos globales sin evidencia.
3. Fijar una versión de scanner y configuración común, analizar el commit baseline confirmado y la revisión final identificable con el mismo alcance, y conservar métricas/resultados reales para TASK-15/23/24.

Hasta completar estos pasos, no se afirma que SonarQube haya analizado el proyecto ni se asignan valores cero a métricas ausentes.

## Instancia separada para PracticaAgents

Se desplegó una instancia nueva conforme a `docs/sonarqube-local.md`: SonarQube Community Build `26.12.0.136340` en `127.0.0.1:9001`, con PostgreSQL 17 separado y volúmenes propios. El endpoint de versión respondió HTTP 200 y el estado de sistema `UP`. No se reutilizó ni modificó `enginering`, sus volúmenes o el puerto 9000. La instancia nueva sigue sin login/token; no se ejecutaron análisis baseline/final.

## Resolución

El 2026-12-11 se analizaron el baseline y el estado final en la instancia aislada `127.0.0.1:9001` con un token de proyecto (`Execute Analysis`) guardado en el `.env` ignorado. El scanner Maven no volvió a encontrar el 403 y ambos análisis pasaron el Quality Gate. Ese token no tiene permiso para `/api/project_analyses/search` (responde `Insufficient privileges`), pero sí para leer medidas, issues y Quality Gate. Resultados en `docs/sonarqube-local.md`.
