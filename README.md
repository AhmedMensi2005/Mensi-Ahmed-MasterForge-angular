# MasterForge

MasterForge is a gamified learning platform built with Angular, Spring Boot,
and PostgreSQL.

## Start the three services with Docker

1. Copy `.env.example` to `.env` and adjust the local PostgreSQL credentials if needed.
2. Run `docker compose up --build` from the repository root.
3. Open the frontend at <http://localhost:4200>, the API at <http://localhost:8080/api/health>, and Swagger UI at <http://localhost:8080/swagger-ui/index.html>.

The Compose stack contains `frontend`, `backend`, and `db` services. PostgreSQL
data is stored in the `postgres_data` volume.

## VS Code development

Open the repository folder in VS Code. The workspace recommends the Angular,
Java/Spring, and Docker extensions. Start the full stack from the VS Code
terminal or another terminal at the repository root with:

```sh
docker compose up --build
```

This builds and starts the Angular frontend, Spring Boot API, and PostgreSQL
database. No local Maven or Java installation is needed for the Compose workflow.

The local `.env` file is ignored by Git. Do not use its development password in
a deployed environment.
