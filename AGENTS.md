# MasterForge — Project Instructions

## Project
MasterForge is an individual university project: a gamified learning
platform based on skill trees, QCMs, XP, badges and verified skills.

## Stack
- Frontend: Angular (use NgModules, not standalone components).
- Backend: Java Spring Boot, Maven.
- Database: PostgreSQL.
- API documentation: OpenAPI / Swagger UI.
- Deployment: Docker and Docker Compose.

## Academic requirements
The implementation must demonstrate:
- Reusable Angular components with @Input and @Output.
- Structural directives and at least one custom pipe.
- Services and dependency injection.
- Routing and route parameters.
- Reactive forms, including a custom validator.
- HttpClient and complete CRUD operations.
- State management using services and Signals.
- Unit tests for at least one service and one component.
- REST API with at least two entities offering complete CRUD.
- Documented endpoints with Swagger/OpenAPI.
- Docker Compose startup using: docker compose up --build.

## Development rules
- Work in small, understandable steps.
- Explain important technical decisions briefly.
- Do not generate the entire application in one operation.
- Do not introduce unnecessary dependencies.
- Prefer readable, maintainable and typed code.
- Do not invent functionality that is outside the project scope.
- Never claim a feature or test works without verifying it.
- Preserve the existing project architecture unless a change is justified.
- Add external code sources to README.md when used.

## Workflow
1. Inspect before modifying.
2. Propose a short implementation plan.
3. Work on one logical task at a time.
4. Run relevant tests and report their results.
5. Update documentation when necessary.
6. Wait for my approval at important design and architecture decisions.

## Important
I am learning these technologies. Do not hide the implementation behind
large amounts of generated code. I must be able to explain the code
during my individual university presentation.