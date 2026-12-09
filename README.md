# Catálogo de productos

Proyecto de práctica para aprender automatización con **Docker**, **GitHub**, **Jira** y **Jenkins**.

- **API REST** en Java 21 + Spring Boot 4.2 (CRUD de productos)
- **PostgreSQL 16** en Docker
- **Flyway** para versionar el esquema (lo ejecuta la API al arrancar)
- **Adminer** para ver la base de datos desde el navegador

## Requisitos

- Docker Desktop
- Para desarrollar en local: JDK 21 y Maven (o el Maven integrado de IntelliJ / STS)

## Opción A: todo en Docker

```bash
cp .env.example .env          # solo la primera vez (ya viene un .env local creado)
docker compose up -d --build
docker compose logs -f api    # verás Flyway aplicando las migraciones
```

## Opción B: base de datos en Docker y API desde el IDE

```bash
docker compose up -d db adminer
cd api
mvn spring-boot:run           # o ejecuta CatalogoApplication desde el IDE
```

La API lee las credenciales del fichero `.env` de la raíz, así que no hay contraseñas en el código.

## URLs

| Qué              | URL                                      |
|------------------|------------------------------------------|
| API              | http://localhost:8082/api/productos      |
| Salud            | http://localhost:8082/actuator/health    |
| Adminer          | http://localhost:8081 (servidor `db`, datos del `.env`) |

## Endpoints

| Método | Ruta                    | Descripción          |
|--------|-------------------------|----------------------|
| GET    | `/api/productos`        | Listar               |
| GET    | `/api/productos/{id}`   | Obtener uno          |
| POST   | `/api/productos`        | Crear                |
| PUT    | `/api/productos/{id}`   | Actualizar           |
| DELETE | `/api/productos/{id}`   | Borrar               |

En `api/productos.http` tienes peticiones listas para lanzar desde IntelliJ o VS Code (extensión REST Client). Con curl:

```bash
curl http://localhost:8082/api/productos
curl -X POST http://localhost:8082/api/productos \
  -H "Content-Type: application/json" \
  -d '{"sku":"WEB-001","nombre":"Webcam","precio":49.90}'
```

## Tests

```bash
cd api
mvn test
```

## Migraciones

Están en `api/src/main/resources/db/migration/` con el formato `V<n>__descripcion.sql`.
Nunca se modifica una migración ya aplicada: se crea una nueva y se reinicia la API.
Hibernate está en modo `validate`: si la entidad Java no encaja con la tabla, la API no arranca.

## Estructura

```
catalogo-productos/
├── docker-compose.yml
├── .env.example
├── api/
│   ├── Dockerfile
│   ├── pom.xml
│   ├── productos.http
│   └── src/
│       ├── main/java/com/ejemplo/catalogo/
│       │   ├── CatalogoApplication.java
│       │   └── producto/   (entidad, repositorio, servicio, controlador, DTOs, errores)
│       ├── main/resources/
│       │   ├── application.yml
│       │   └── db/migration/   (V1, V2…)
│       └── test/java/…/ProductoControllerTest.java
└── README.md
```

## Hoja de ruta

- [x] Fase 1 – Docker: PostgreSQL + API Spring Boot + Flyway + Adminer
- [ ] Fase 2 – GitHub: repositorio, ramas protegidas y GitHub Actions
- [ ] Fase 3 – Jira: tickets, smart commits y automatizaciones
- [ ] Fase 4 – Jenkins: pipeline con Jenkinsfile y webhook
# catalogo-productos
