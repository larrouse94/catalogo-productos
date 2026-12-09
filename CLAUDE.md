# Normas del proyecto catalogo-productos

API REST en Java 21 + Spring Boot 4 con PostgreSQL y migraciones Flyway.
El código está en `api/`. Responde y comenta siempre **en español**.

## Qué revisar en cada pull request

### Arquitectura
- Capas: `Controller` → `Service` → `Repository`. El controlador no accede al repositorio directamente.
- Los controladores nunca devuelven ni reciben entidades JPA: se usan los records `*Request` y `*Response`.
- La lógica de negocio va en el servicio, no en el controlador.

### Base de datos y migraciones
- Todo cambio de esquema va en una migración nueva en `api/src/main/resources/db/migration/`.
- **Nunca** se modifica una migración ya existente en `main`. Si un PR edita una, márcalo como error grave.
- Los números de versión son correlativos y no se repiten (`V1`, `V2`, `V3`…).
- Si se añade o cambia una columna, la entidad Java debe cambiar a la vez (Hibernate está en modo `validate`).
- Nada de SQL construido concatenando texto: solo consultas parametrizadas o métodos de Spring Data.

### Errores y validación
- Los datos de entrada se validan con Bean Validation (`@NotBlank`, `@PositiveOrZero`…) en los `*Request`.
- Los errores conocidos no pueden acabar en un 500: se traducen en `ManejadorErrores` a `ProblemDetail` con el código adecuado (400, 404, 409…).
- Prohibidos los `catch` vacíos o que se traguen la excepción sin registrarla.

### Seguridad
- Ninguna contraseña, token ni URL interna escrita en el código o en `application.yml`. Todo va por variables de entorno o `.env`.
- El fichero `.env` nunca debe aparecer en un PR.

### Tests
- Todo comportamiento nuevo del controlador lleva su test en `ProductoControllerTest` (o en la clase de test equivalente).
- Si un PR cambia lógica y no añade ni modifica tests, indícalo.

### Convenciones
- Código, nombres y comentarios en español, igual que el resto del proyecto.
- El título del PR y los commits empiezan por la clave de Jira: `PROD-123 Descripción`.

## Qué NO comentar
- Estilo o formato que no afecte al funcionamiento (espacios, orden de imports).
- Preferencias personales sin un motivo concreto.
- Comenta solo problemas reales e indica siempre el motivo y una propuesta de solución.
