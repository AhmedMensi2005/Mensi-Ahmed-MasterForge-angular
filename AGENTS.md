# MasterForge — Project Instructions

## Project
**MasterForge** est une plateforme d’apprentissage gamifiée qui permet aux étudiants de développer et valider leurs compétences à travers des parcours interactifs sous forme d’arbres de compétences. Grâce à des QCM, les étudiants débloquent de nouvelles compétences, gagnent des points XP et obtiennent des badges selon leurs performances. Les enseignants peuvent créer des classes, organiser les parcours d’apprentissage et suivre la progression des étudiants à travers des tableaux de bord. La plateforme permet également d’exporter les compétences validées dans un CV.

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

# University Assignment — Mandatory Requirements

## 1. Individual Project
- This is an individual university project.
- All implementation decisions must be understood by the student.
- Do not copy another student's work.
- Cite external code sources and references in README.md.
- Prefer understandable code over unnecessarily complex implementations.
- The student must be able to explain the architecture and code during the individual presentation.

## 2. Angular Requirements

The frontend must demonstrate:

- Reusable components.
- Component communication using @Input() and @Output().
- Structural directives: *ngIf, *ngFor or their modern equivalents.
- At least one custom Angular pipe.
- Services and dependency injection.
- Routing and route parameters.
- Reactive forms with validation.
- At least one custom form validator.
- HttpClient for REST API communication.
- Complete CRUD operations.
- State management using services and Signals.
- Unit tests for at least one service and one component.

Bonus requirements:
- Route guards for authentication and authorization.
- HTTP interceptors for token handling and centralized error handling.

## 3. Backend and REST API Requirements

- Use Spring Boot with Java and Maven.
- Implement at least two entities with complete CRUD operations.
- Follow REST conventions.
- Validate incoming data.
- Document every endpoint with OpenAPI/Swagger.
- Document endpoint descriptions, parameters, request bodies and response codes.
- Swagger UI must be accessible through /swagger-ui/index.html or the configured Swagger URL.
- OpenAPI documentation must be accessible through /api-docs or the configured URL.
- Include a Swagger UI screenshot in README.md.

## 4. Database Requirements

- Use PostgreSQL.
- Use appropriate entity relationships and constraints.
- Use database migrations with Flyway.
- Never commit database passwords or secrets.
- Keep configuration in environment variables.
- Provide .env.example with placeholder values.

## 5. Docker Requirements

The entire project must start with:

    docker compose up --build

Required files:
- frontend/Dockerfile
- backend/Dockerfile
- docker-compose.yml
- .dockerignore
- .env.example

Frontend Dockerfile:
- Use a multi-stage build.
- Build Angular with Node.js.
- Serve the production build using Nginx.

Docker Compose:
- Orchestrate frontend, backend and PostgreSQL.
- Configure persistent database storage.
- Configure service dependencies and health checks where appropriate.
- Ensure frontend API requests reach the backend correctly inside Docker.
- Do not rely on localhost URLs between containers.

Verify the complete deployment before considering it finished.

## 6. Git and GitHub Rules

- Repository naming convention: nom-prenom-projet-angular.
- Add the professor as a repository collaborator.

Branching:
- Use a separate branch for every feature.
- Examples:
  - feature/authentication
  - feature/class-management
  - feature/skill-tree
  - feature/qcm
  - feature/dashboard
  - fix/api-validation

Commits:
- Commit regularly throughout development.
- Use clear, descriptive commit messages.
- Avoid large commits containing unrelated changes.
- Never wait until the deadline to commit the entire project.

Pull Requests:
- Use Pull Requests to integrate feature branches into the main branch.
- Review changes before merging.
- Keep the main branch stable.

IMPORTANT GIT RESTRICTIONS:
- Never push directly to main unless explicitly authorized.
- Never force-push.
- Never delete branches without permission.
- Never rewrite Git history.
- Never commit .env files, credentials, tokens or secrets.
- Never merge a Pull Request without my approval.
- Never create or publish a GitHub repository without my explicit approval.
- Before committing or pushing, show me the proposed changes and ask for approval.

## 7. GitHub Projects — Kanban

Create a GitHub Project named:

    Suivi du projet - MasterForge

Required columns:
1. Backlog
2. À faire
3. En cours
4. En revue
5. Terminé

Each task should be represented by an Issue containing:
- Title.
- Description.
- Responsible person.
- Deadline when applicable.
- Status.

Track these activities:
- Requirements analysis.
- UI/UX design.
- Database design.
- Backend development.
- Frontend development.
- Testing.
- Docker deployment.
- Documentation.
- Final report.
- Presentation.

Do not create or modify GitHub Issues or Projects without my approval.

## 8. Repository Structure

    masterforge/
    ├── README.md
    ├── docker-compose.yml
    ├── .env.example
    ├── .gitignore
    ├── .dockerignore
    ├── frontend/
    │   └── Dockerfile
    ├── backend/
    │   └── Dockerfile
    ├── docs/
    ├── rapport/
    └── presentation/

## 9. README Requirements

README.md must contain:
- Project description.
- Main features.
- Technologies used.
- Prerequisites.
- Installation instructions.
- Docker startup command.
- Application access URL.
- Swagger UI URL.
- Database configuration instructions.
- Swagger UI screenshot.
- Architecture overview.
- External sources and references.

## 10. Final Deliverables

Before considering the project complete, verify:

- GitHub repository is complete and up to date.
- Angular application works.
- REST API works.
- CRUD operations work.
- Swagger documentation is complete.
- Unit tests pass.
- Docker Compose starts the entire application.
- README is complete.
- PDF report is prepared in rapport/.
- Presentation is prepared in presentation/.
- Student can explain the implementation individually.

## 11. Codex Working Restrictions

- Do not implement everything in one operation.
- Work incrementally, feature by feature.
- Do not skip required assignment criteria.
- Do not claim completion without testing.
- Report missing requirements honestly.
- Explain important technical decisions.
- Ask before performing destructive operations.
- Ask before committing, pushing, merging or changing remote GitHub resources.
- Keep a checklist of assignment requirements and their implementation status.