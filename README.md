# MasterForge

MasterForge is a gamified learning platform built with Angular, Spring Boot,
and PostgreSQL.

## Start the three services with Docker

1. Copy `.env.example` to `.env`, set local PostgreSQL credentials, and replace `JWT_SECRET` with a Base64-encoded random 32-byte value (for example, `openssl rand -base64 32`).
2. Run `docker compose up --build` from the repository root.
3. Open the frontend at <http://localhost:4200>, the API at <http://localhost:8080/api/health>, and Swagger UI at <http://localhost:8080/swagger-ui/index.html>.

The Compose stack contains `frontend`, `backend`, and `db` services. PostgreSQL
data is stored in the `postgres_data` volume.

## Authentication API

- `POST /api/auth/register` creates a user and returns an access token.
- `POST /api/auth/login` accepts an email and password and returns an access token.
- `GET /api/auth/me` returns the current user's profile; send `Authorization: Bearer <accessToken>`.

The access token is a signed JWT and expires after 15 minutes by default. Set
`JWT_ACCESS_TOKEN_TTL` to a Java duration such as `PT30M` to change it. Passwords
are stored as BCrypt hashes. Users do not have roles.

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
