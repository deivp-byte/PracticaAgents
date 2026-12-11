# Instrucciones del proyecto

## Stack y alcance

- El proyecto es una aplicación CRUD pequeña con Java, Spring Boot y Maven; Angular y TypeScript; PostgreSQL; Docker; OpenSpec; JUnit 5; Playwright; PIT y SonarQube.
- Usa los artefactos OpenSpec aprobados como fuente de verdad para alcance y comportamiento. No añadas funcionalidad por iniciativa propia.
- Si falta un requisito, hay una contradicción o se solicita un cambio de alcance, explica la brecha y pide a la persona responsable que actualice o apruebe la especificación antes de implementar.
- Trabaja en una tarea pequeña identificada. Antes de cambiar código, lee la propuesta, especificación, diseño, ADR y tarea pertinentes.
- Respeta la arquitectura y convenciones existentes. No añadas dependencias ni cambies el esquema de base de datos sin justificación documentada y aprobación.

## Seguridad y evidencia

- No expongas credenciales. Usa variables de entorno y configuración local ignorada por Git para secretos.
- No afirmes que una prueba, análisis o verificación pasó si no observaste su salida.
- Al entregar trabajo, indica archivos afectados, comprobaciones ejecutadas y resultados observados, riesgos pendientes y comandos o enlaces de evidencia que permitan reproducirlo.
- La persona estudiante conserva la decisión sobre el alcance, aprueba las propuestas y revisa los cambios antes de darlos por aceptados.
