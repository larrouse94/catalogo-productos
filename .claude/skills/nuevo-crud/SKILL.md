---
name: nuevo-crud
description: Crea una entidad nueva con su API REST completa (migración Flyway, entidad JPA, DTOs, repositorio, servicio, controlador y tests) siguiendo el patrón de Producto. Úsala cuando se pida crear un CRUD, una tabla nueva con sus endpoints o "algo como productos pero para X".
---
# Crear un CRUD nuevo

## 1. Antes de empezar, pregunta

La clave del jira para crear la rama a partir de main.
El nombre de la entidad. Por ejemplo podría ser Categoria

Los campos y qué campos son únicos. Con un selector me irás preguntando el tipo
aunque claude seleccionará por defecto el que considere oportuno de manera intuitiva.

La validación de campos igual, que sea algo intuitivo.

Al finalizar estas 4 comprobaciones, me harás un resumen de lo que vas a crear
y si estoy de acuerdo con eso. Si es así, lo generas.

## 2. Genera el código

Sigue exactamente el patrón de `Producto` (lee esos ficheros antes de empezar).
Para una entidad `Xxx`, en este orden:

1. **Rama**: actualiza `main` y crea la rama `PROD-123-xxx` a partir de ella.
2. **Migración**: mira cuál es la última en `api/src/main/resources/db/migration/`
   y crea la siguiente, por ejemplo `V5__crear_tabla_xxx.sql`. Nunca modifiques las existentes.
3. **Entidad** `Xxx.java` → como `Producto.java`
4. **DTOs** `XxxRequest.java` y `XxxResponse.java` → como los de Producto
5. **Repositorio** `XxxRepository.java`
6. **Excepciones** `XxxNoEncontradoException` (y la de duplicado si hay campos únicos)
7. **Servicio** `XxxService.java`
8. **Controlador** `XxxController.java` en `/api/<entidad-en-plural>`
9. **Errores**: añade las excepciones nuevas a `ManejadorErrores.java`
10. **Tests** `XxxControllerTest.java` → listar, 404 y validación de un campo obligatorio
11. **Peticiones de ejemplo** en `api/<entidad>.http`

Todo va en el paquete `com.ejemplo.catalogo.<entidad>`.

## 3. Comprueba antes de terminar

1. Ejecuta `mvn test` dentro de `api/`. Si falla, corrígelo. No des la tarea por terminada con tests en rojo.
2. Revisa que todo cumple las normas de `CLAUDE.md`.
3. Haz commit con el mensaje `PROD-123 Crear CRUD de Xxx`.
4. Muestra un resumen: ficheros creados, endpoints nuevos y cómo probarlos.

## 4. No hagas nunca

- Modificar migraciones existentes ni ficheros de `Producto`, salvo `ManejadorErrores.java`.
- Añadir dependencias al `pom.xml` sin preguntar.
- Hacer `git push` ni fusionar en `main`: eso lo decide la persona.