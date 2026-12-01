# conference-demo

A small Spring Boot REST API for managing conference **sessions** and **speakers**, backed by PostgreSQL.

The Maven project lives in the [`conference-demo/`](conference-demo) folder.

The repository also hosts an unrelated project, [`euromillions-generator/`](euromillions-generator): a Spring Boot generator of rarely played Euromillions grids (see its own README, in French).

## Requirements

- Java 8 or newer
- A PostgreSQL database that already contains the `sessions`, `speakers` and `session_speakers` tables (the app does not create the schema: `ddl-auto=none`)

## Configuration

The database connection is read from environment variables:

| Variable      | Default                                     |
|---------------|---------------------------------------------|
| `DB_URL`      | `jdbc:postgresql://localhost:5432/postgres` |
| `DB_USERNAME` | `postgres`                                  |
| `DB_PASSWORD` | *(empty)*                                   |

Never commit real credentials to `application.properties`.

## Run

```bash
cd conference-demo
DB_URL=jdbc:postgresql://localhost:5432/conference DB_PASSWORD=secret ./mvnw spring-boot:run
```

## Test

Tests use an in-memory H2 database, so no PostgreSQL is needed:

```bash
cd conference-demo
./mvnw test
```

## Endpoints

| Method | Path                     | Description                                        |
|--------|--------------------------|----------------------------------------------------|
| GET    | `/`                      | App version                                        |
| GET    | `/api/v1/sessions`       | List sessions                                      |
| GET    | `/api/v1/sessions/{id}`  | Get a session (404 if missing)                     |
| POST   | `/api/v1/sessions`       | Create a session (201)                             |
| PUT    | `/api/v1/sessions/{id}`  | Update a session (404 if missing)                  |
| DELETE | `/api/v1/sessions/{id}`  | Delete a session and its speaker links (204)       |
| GET    | `/api/v1/speakers`       | List speakers                                      |
| GET    | `/api/v1/speakers/{id}`  | Get a speaker (404 if missing)                     |
| POST   | `/api/v1/speakers`       | Create a speaker (201)                             |
| PUT    | `/api/v1/speakers/{id}`  | Update a speaker (404 if missing)                  |
| DELETE | `/api/v1/speakers/{id}`  | Delete a speaker (204, 409 if still in a session)  |
