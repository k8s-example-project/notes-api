# notes-api

REST API for a notes application. Spring Boot 4, Java 21, PostgreSQL, Flyway, Spring Security (HTTP Basic), SpringDoc OpenAPI.

## Prerequisites

- **Java 21** (Eclipse Temurin or OpenJDK)
- **Maven 3.9+**
- **PostgreSQL** (for datasource; create a database e.g. `notesdb`)
- **Docker** (optional, for running the app in a container)

## Project structure

```
notes-api/
├── .github/workflows/docker-publish.yml # GitHub Actions workflow for building and pushing the Docker image
├── src/main/java/shgo/k8s/example/notes_api/
│   ├── config/          # Security, CORS, OpenAPI
│   ├── controller/      # REST endpoints (notes CRUD)
│   ├── dto/             # Request/response DTOs
│   ├── entity/          # JPA entities
│   ├── exception/       # Exception handling
│   ├── repository/      # JPA repositories
│   ├── security/        # Security related classes
│   ├── service/         # Business logic
│   └── NotesApiApplication.java
├── src/main/resources/
│   ├── application.properties
│   └── db/migration/    # Flyway SQL migrations
├── Dockerfile           # Multi-stage build (Eclipse Temurin)
└── pom.xml
```

## Environment variables

All have defaults in `application.properties`; override with env vars or `-D` when running.

| Variable | Description | Default |
|----------|-------------|---------|
| `SPRING_DATASOURCE_URL` | PostgreSQL JDBC URL | `jdbc:postgresql://localhost:5432/notesdb` |
| `SPRING_DATASOURCE_USERNAME` | DB user | `postgres` |
| `SPRING_DATASOURCE_PASSWORD` | DB password | `postgres` |
| `FRONTEND_URL` | Allowed CORS origin (e.g. dev server) | `http://localhost:5173` |

## How to run

### 1. Run locally (Maven)

Ensure PostgreSQL is running and a database exists (e.g. `createdb notesdb`). Then:

```bash
./mvnw spring-boot:run
```

Or with explicit env vars:

```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/notesdb
export SPRING_DATASOURCE_USERNAME=postgres
export SPRING_DATASOURCE_PASSWORD=postgres
./mvnw spring-boot:run
```

API: **http://localhost:8080**  
Swagger UI: **http://localhost:8080/swagger-ui.html**

### 2. Run with Docker

Build the image:

```bash
docker build -t notes-api .
```

Run the container (PostgreSQL on host; use `host.docker.internal` so the container can reach it on Windows/Mac):

```bash
docker run --rm -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/notesdb \
  -e SPRING_DATASOURCE_USERNAME=postgres \
  -e SPRING_DATASOURCE_PASSWORD=postgres \
  -e FRONTEND_URL=http://localhost:5173 \
  notes-api
```

### Default user credentials

- `gleb` / `gleb123`
- `test` / `test123`