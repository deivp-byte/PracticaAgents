# Análisis de mutantes PIT supervivientes

## Evidencia inicial

La salida PIT registrada al inicio de `sessions/2026-12-10.md`, antes de añadir las pruebas, fue 115 mutaciones, 82 detectadas (71%), fuerza 86% y cobertura de líneas 87% (220/253). Es una referencia histórica; el informe generado fue reemplazado por la ejecución final.

Se eligieron tres supervivientes de mutaciones que eliminan efectos observables requeridos. El informe HTML identifica su clase, método, mutación y estado `SURVIVED`; ningún cambio de producción se justifica para corregir estos huecos.

| Mutación superviviente observada | Por qué sobrevivía | Prueba de requisito añadida o reforzada |
|---|---|---|
| `LibroService.actualizar`: eliminación de la llamada a `validar` | Las pruebas cubrían ISBN inválido al crear, pero no al actualizar. | `LibroServiceTest.rechazaActualizarConIsbnInvalido` exige `ValidacionException` y el campo `isbn`, conforme a CAT-ACC-03/05. |
| `LibroService.actualizar`: eliminación de `existente.setIsbn(cambios.getIsbn())` | El caso CRUD cambiaba ISBN, pero solo comprobaba título e id. | `creaConsultaActualizaYEliminaLibroSinHistorial` ahora comprueba el ISBN actualizado, conforme a CAT-ACC-02. |
| `PrestatarioService.actualizar`: eliminación de `existente.setCorreo(cambios.getCorreo())` | El caso CRUD actualizaba a un correo equivalente al original tras normalizar, por lo que la omisión no era observable. | El caso CRUD usa un correo distinto y comprueba su persistencia, conforme a PRE-ACC-03. |

## Verificación posterior

Se observaron `mvn -B -ntp test` con 37 pruebas, cero fallos/errores, contra PostgreSQL 17.12 local, y `mvn -B -ntp org.pitest:pitest-maven:mutationCoverage` con BUILD SUCCESS. La ejecución final generó 117 mutaciones, detectó 87 (74%), fuerza 90% y cobertura de líneas mutadas de 87% (225/258); 20 mutaciones quedaron sin cobertura.

El informe nuevo confirma las tres detecciones: el mutante de validación ISBN en actualización fue detectado por `rechazaActualizarConIsbnInvalido`; el mutante que elimina `Libro.setIsbn` en actualización y el que elimina `Prestatario.setCorreo` en actualización fueron detectados por sus respectivos casos CRUD. La ejecución dejó otros supervivientes y mutantes sin cobertura; no se afirma que la suite sea exhaustiva.

## Reproducción

Las aserciones están en `backend/src/test/java/es/biblioteca/catalogo/application/LibroServiceTest.java` y `backend/src/test/java/es/biblioteca/prestatarios/application/PrestatarioServiceTest.java`. El informe PIT generado se encuentra en `backend/target/pit-reports/index.html`.

Comandos de reproducción desde `backend/`:

```powershell
mvn -B -ntp test
mvn -B -ntp org.pitest:pitest-maven:mutationCoverage
```

La suite requiere PostgreSQL local conforme a `docs/adr/ADR-001-postgresql-aiven.md`.
