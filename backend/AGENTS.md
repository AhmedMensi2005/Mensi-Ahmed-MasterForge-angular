# MasterForge Backend — Agent Instructions

## 1. Project Context

MasterForge is an individual university project: a gamified learning platform based on class learning paths (MasterTrees), skills, QCM exams, XP, badges and verified skills.

The backend exposes a REST API consumed by the Angular frontend.

The backend is responsible for:

- User registration and management.
- Class creation and invitations.
- Class enrollment and membership.
- MasterTree creation and management inside the user's owned class.
- Skill creation and prerequisites.
- QCM exam creation and evaluation.
- Student attempts and progress.
- XP, levels and badges.
- Leaderboards and statistics.
- Verified skills for CV export.

### Core architectural concepts

**Users**

- Every registered user has the same permissions.
- There are no STUDENT or PROFESSOR roles.
- Any user can create exactly one class.
- Any user can create multiple MasterTrees inside their owned class.
- Users can join classes created by other users.
- Users manage the resources they own.

**Classes**

- A user can own at most one class.
- A class has one owner (its creator).
- The owner can invite other users to join.
- Users can participate in multiple classes.
- A class can contain multiple MasterTrees.
- Class membership does not automatically grant ownership of its MasterTrees.

**MasterTrees**

- Every MasterTree belongs to a LearningClass.
- A user can create multiple MasterTrees only inside their owned class.
- Each MasterTree belongs to one creator.
- A MasterTree contains multiple skills.
- Each skill can have prerequisites and an associated QCM exam.
- A MasterTree must always be associated with its class.
- The final master skill represents completion of the learning path.

## 2. Technology Stack

- Java: compatible LTS version.
- Spring Boot.
- Maven.
- Spring Web.
- Spring Data JPA.
- PostgreSQL.
- Jakarta Bean Validation.
- Flyway.
- Springdoc OpenAPI / Swagger UI.
- JUnit 5 and Mockito.

Inspect existing versions and dependencies before changing them. Do not upgrade or install dependencies without a reason.

## 3. Mandatory Architecture

Use a layered architecture:

```text
com.masterforge/
├── MasterForgeApplication.java
├── config/
├── controller/
├── service/
│   └── impl/
├── repository/
├── entity/
├── dto/
│   ├── request/
│   └── response/
├── mapper/
├── exception/
├── security/
└── enums/
```

Responsibilities:

- Controller: bind HTTP routes, validate request DTOs with `@Valid`, obtain the authenticated principal, delegate to one service operation, and return a response DTO/status code.
- Service: business logic and validation of business rules.
- Repository: database access.
- Entity: JPA persistence model.
- DTO: API request and response models.
- Mapper: entity-to-DTO conversion.
- Exception: centralized error handling.
- Config: application configuration.
- Enums: controlled values.

Rules:

- Never put business rules, ownership checks, repository calls, persistence operations, code generation, or DTO mapping in controllers. Keep these in services, repositories, generators, or mappers according to their responsibility.
- A controller may read `Authentication` to pass its principal identity to a service; it must not use client-supplied user IDs to determine ownership.
- Keep controller methods short and free of branching except for HTTP-level concerns. Services own authorization and business decisions.
- Never expose JPA entities directly in API responses.
- Use constructor injection.
- Use DTOs for incoming and outgoing data.
- Use transactions for operations involving multiple database changes.
- Keep classes focused and understandable.
- Avoid unnecessary abstractions.

## 4. Database Model

Use the approved MasterForge class diagram as a reference, but adapt it to the updated requirements.

### Main entities

**Users and classes**

- User
- LearningClass
- ClassEnrollment

**Learning paths**

- MasterTree
- Skill
- SkillPrerequisite
- CourseResource
- UserSkill

**Assessments**

- Quiz
- Question
- AnswerOption
- QuizAttempt
- AttemptAnswer

**Rewards**

- XPTransaction
- Badge
- UserBadge

Do not invent additional entities without explaining why they are necessary.

### Important relationships

**User and LearningClass**

- A User can create at most one LearningClass record.
- Each LearningClass has exactly one owner (creator).
- A User can join multiple classes.
- A LearningClass has multiple enrolled users.
- A class owner can invite other users.
- Prevent duplicate enrollment.
- The class owner is not a special user role; ownership is a relationship.

**User and MasterTree**

- A User can create multiple MasterTrees only inside their owned class.
- Each MasterTree has exactly one creator.
- Every MasterTree belongs to one LearningClass.
- A LearningClass can contain multiple MasterTrees.
- A MasterTree contains multiple Skills.

**Skills**

- A MasterTree contains multiple Skill records.
- A Skill has a title, description, difficulty, XP reward, unique roadmap position, final-skill flag and timestamps.
- Position numbers start at 1 and are unique inside a MasterTree.
- A MasterTree can have at most one final master skill, enforced by PostgreSQL and the service.
- The final master skill must be the skill with the highest roadmap position.
- Prerequisite links are unique, cannot self-reference, and must stay within the same MasterTree.
- Prerequisite graphs must remain acyclic.
- If a final skill is designated, every skill in its MasterTree must be reachable through its prerequisite chain, and it cannot be a prerequisite of another skill.
- Deleting a skill is not blocked by prerequisite or final-skill reachability rules. Transfer the deleted skill's prerequisites to each direct dependent (skipping duplicate links) before removing links to the deleted skill.
- Only the owner of the containing class can create, update or delete its Skills.
- Skills can have multiple prerequisites.
- A Skill can have one QCM Quiz.
- UserSkill tracks a user's progress for a Skill.

**Quizzes**

- A Quiz contains multiple Questions.
- A Question contains multiple AnswerOptions.
- Questions support single-answer or multiple-answer selection.
- A User can make multiple QuizAttempts.
- A QuizAttempt stores selected answers through AttemptAnswer.

**Rewards**

- XPTransaction records XP changes.
- UserBadge tracks badges earned by a User.

### Database constraints

- User email must be unique.
- UserSkill must have a unique combination of user_id and skill_id.
- UserBadge must have a unique combination of user_id and badge_id.
- SkillPrerequisite must prevent duplicate prerequisite links.
- Skill positions must be unique within a MasterTree.
- Each MasterTree may have at most one skill marked final.
- A Skill cannot be its own prerequisite.
- Every MasterTree must have one creator.
- A MasterTree must have a non-null class_id.
- A LearningClass must have exactly one owner.
- A user's owner_id can appear on at most one LearningClass.
- Every LearningClass has exactly one unique active join code.
- ClassEnrollment must prevent duplicate memberships.
- Prevent duplicate rewards for the same achievement or attempt.

Use appropriate foreign keys, indexes, nullability and deletion rules.

Do not cascade-delete historical attempts, XP transactions or earned badges without an explicit business decision.

## 5. Enums

Use Java enums for controlled values.

Suggested enums:

**Visibility**

- PUBLIC
- PRIVATE

**Difficulty**

- BEGINNER
- INTERMEDIATE
- ADVANCED

**SkillStatus**

- LOCKED
- AVAILABLE
- IN_PROGRESS
- COMPLETED

**ResourceType**

- ARTICLE
- VIDEO
- DOCUMENT
- COURSE
- OTHER

**QuestionType**

- SINGLE_CHOICE
- MULTIPLE_CHOICE

**BadgeType**

- FIRST_SKILL
- PERFECT_SCORE
- BRANCH_COMPLETED
- MASTER_TREE_COMPLETED
- CLASS_COMPLETED
- LEARNING_STREAK

Do not introduce STUDENT or PROFESSOR roles.

Do not use arbitrary strings for controlled states.

## 6. REST API Requirements

Use REST conventions.

Minimum two complete CRUD resources:

- LearningClass
- MasterTree
- Skill

### Learning classes

- GET /api/classes
- GET /api/classes/{id}
- POST /api/classes
- PUT /api/classes/{id}
- DELETE /api/classes/{id}
- GET /api/classes/my-class
- GET /api/classes/joined
- POST /api/classes/join (request body contains joinCode)
- GET /api/classes/{id}/members
- GET /api/classes/{id}/join-code
- POST /api/classes/{id}/regenerate-join-code
- DELETE /api/classes/{id}/members/me

### MasterTrees

- GET /api/mastertrees
- GET /api/mastertrees/{id}
- POST /api/classes/{classId}/mastertrees
- PUT /api/mastertrees/{id}
- DELETE /api/mastertrees/{id}
- GET /api/classes/{classId}/mastertrees

Only the class owner can create a MasterTree in that class. Class members may
read its trees when authorized by the class visibility and membership rules.

Every MasterTree belongs to a class and is accessible to authorized class members.

### Skills

- GET /api/mastertrees/{masterTreeId}/skills
- GET /api/skills/{id}
- POST /api/mastertrees/{masterTreeId}/skills
- PUT /api/skills/{id}
- DELETE /api/skills/{id}

Skill collections are paginated and ordered by roadmap position. Final-skill
uniqueness is enforced by a partial unique index. Prerequisite routes are
owner-managed and preserve an acyclic graph and final-skill reachability.

### Skill prerequisites

- GET /api/skills/{skillId}/prerequisites
- GET /api/skills/{skillId}/dependents
- POST /api/skills/{skillId}/prerequisites/{prerequisiteSkillId}
- DELETE /api/skills/{skillId}/prerequisites/{prerequisiteSkillId}

In this API, `skillId` depends on `prerequisiteSkillId`. Only the class owner
may add or remove links. Keep links within one MasterTree, reject duplicates,
self-links and cycles, and preserve final-skill reachability whenever a final
skill exists. Use the SkillService for these rules; controllers should delegate
to services. V5 enforces same-tree membership, uniqueness and no-self-links in
PostgreSQL as a second line of defense.

### QCM exams

- GET /api/quizzes/{id}
- POST /api/quizzes
- PUT /api/quizzes/{id}
- DELETE /api/quizzes/{id}
- POST /api/quizzes/{id}/attempts
- GET /api/quizzes/{id}/attempts

Use:

- GET for retrieval.
- POST for creation.
- PUT for full updates.
- PATCH for partial updates when necessary.
- DELETE for deletion.

Use appropriate HTTP status codes:

- 200 OK
- 201 Created
- 204 No Content
- 400 Bad Request
- 401 Unauthorized
- 403 Forbidden
- 404 Not Found
- 409 Conflict
- 500 Internal Server Error

Use pagination for potentially large collections.

Only implement endpoints that correspond to actual functionality.

## 7. Swagger UI / OpenAPI

Use Springdoc OpenAPI.

Expected URLs:

- Swagger UI: /swagger-ui/index.html
- OpenAPI JSON: /api-docs

Configure these paths explicitly.

Every endpoint must be documented using:

- @Tag
- @Operation
- @Parameter
- @ApiResponse
- @Schema
- @ExampleObject where useful

Document:

- Endpoint purpose.
- Path and query parameters.
- Request body fields.
- Response schemas.
- Possible HTTP status codes.
- Validation errors.

Organize endpoints by feature.

Swagger documentation must reflect the actual implementation. Never document an endpoint that does not exist.

Verify Swagger UI by opening it and checking that the endpoints and schemas are displayed correctly.

## 8. Business Rules

### Users and ownership

- All users have equal permissions by default.
- There are no user roles.
- A user can create at most one class and multiple MasterTrees within that owned class.
- A user owns the classes and MasterTrees they create.
- Only the owner can modify or delete their resources.
- Other users can access resources according to their visibility and membership.
- Never trust a user ID sent by the frontend to determine ownership.
- Determine the authenticated user from the security context when authentication is implemented.

### Classes

- Any authenticated user can create their one class only.
- Enforce the one-class-per-owner rule in the service and with a unique owner_id constraint.
- Generate a unique eight-character class join code server-side. Exclude ambiguous characters and enforce code uniqueness in PostgreSQL.
- Every class has exactly one active join code; do not accept a join code in a class creation or update request.
- Normalize submitted join codes by trimming whitespace and uppercasing before lookup.
- Only the owner can view or regenerate a class join code. Regeneration invalidates the old code without changing enrollments.
- Omit joinCode from class responses to anyone except that class's owner.
- Do not allow the class owner to join their own class as a member.
- The creator automatically becomes the class owner.
- A class can be public or private.
- Private classes use the class join code for invitations.
- The owner shares the active join code with other users.
- Students and professors are not separate roles; all participants are simply class members.
- Users can join eligible classes.
- Prevent duplicate enrollment.
- Only the owner can manage class settings and its join code.
- Class membership does not automatically grant permission to edit the class.

### MasterTrees

- Only a class owner can create or manage MasterTrees in their class.
- A user can create multiple MasterTrees in their owned class.
- A MasterTree must belong to exactly one LearningClass.
- A MasterTree must have one creator.
- The class owner manages its skills, prerequisites and quizzes.
- Read access follows the parent class visibility: public classes are readable, while private classes require ownership or enrollment.
- MasterTree visibility is descriptive and does not bypass private class membership.
- Only the class owner can modify or delete a MasterTree.
- Deleting a class must not automatically delete MasterTrees or historical learning progress.
- A class with MasterTrees cannot be deleted until its trees are explicitly removed.

### Skills

- Skills belong to exactly one MasterTree.
- A Skill starts as LOCKED, AVAILABLE or another appropriate status.
- A skill becomes AVAILABLE only when all prerequisites are completed.
- A skill becomes COMPLETED after passing its associated QCM exam.
- Store the completion date.
- Prevent circular prerequisite dependencies.
- A MasterTree's final master skill represents completion of the learning path.

### QCM exams

MasterForge supports QCM exams only.

- Every exam consists of multiple-choice questions.
- Questions support single-answer and multiple-answer formats.
- Each question contains multiple answer options.
- Correct answers must never be exposed before submission.
- The backend calculates the score.
- Passing score is configurable.
- Attempts are stored in the database.
- Respect retry limits and cooldowns if enabled.
- Validate that submitted answers belong to the corresponding question and quiz.
- For multiple-answer questions, validate the complete selected answer set.
- Define whether partial credit is supported; do not assume it.
- A passing attempt can complete the associated skill.
- Store attempt date, score, result and selected answers.

### XP

- Award XP according to server-side rules.
- Record every XP change in XPTransaction.
- Prevent duplicate rewards for the same achievement or attempt.
- Calculate levels consistently.
- Never trust XP values sent by the frontend.

### Badges

- Award badges when their conditions are met.
- Prevent duplicate awards.
- Store the earning date.
- Keep badge conditions in a clear, maintainable structure.

## 9. Validation and Error Handling

Use Jakarta Bean Validation:

- @NotBlank
- @NotNull
- @Email
- @Size
- @Min
- @Max

Use @Valid in controller request bodies.

Implement centralized exception handling with @RestControllerAdvice.

Return consistent error responses.

Do not expose:

- Stack traces.
- Password hashes.
- Internal database details.
- Sensitive configuration.

## 10. Security

Although MasterForge has no user roles, authentication and ownership authorization are still necessary.

When authentication is implemented:

- Use Spring Security.
- Hash passwords with BCrypt or another suitable password encoder.
- Authenticate users.
- Associate created classes and MasterTrees with the authenticated user.
- Enforce ownership checks for resource modification and deletion.
- Check class ownership before allowing management operations.
- Validate resource access on the backend.
- Configure CORS for Angular.
- Never store plain-text passwords.
- Never rely on frontend ownership checks as a security mechanism.

Do not implement STUDENT or PROFESSOR role-based authorization.

## 11. Testing

Use JUnit 5 and Mockito.

Test:

- User registration and authentication.
- Class CRUD.
- Class ownership.
- Class join code generation, normalization, ownership, regeneration and collision retry.
- Class enrollment.
- Duplicate enrollment prevention.
- MasterTree CRUD.
- Class-scoped MasterTree creation.
- Multiple MasterTrees per owned class.
- Required MasterTree-class association.
- Skill CRUD.
- Skill unlocking.
- Circular prerequisite prevention.
- QCM score calculation.
- Single-answer questions.
- Multiple-answer questions.
- Invalid submitted answers.
- Attempt limits.
- XP awarding.
- Badge awarding.
- Validation and exception handling.

Use integration tests for important REST endpoints when appropriate.

Never claim tests pass without executing them.

## 12. PostgreSQL and Flyway

- Use PostgreSQL.
- Use Flyway migrations.
- Keep schema changes versioned.
- Do not rely on Hibernate automatic schema creation in production.
- Never commit database credentials.
- Use environment variables.
- Include .env.example with placeholder values.

Use Docker Compose service names for container-to-container communication.

## 13. Docker

The backend must provide:

- Dockerfile.
- .dockerignore.

The complete application must start with:

```bash
docker compose up --build
```

Verify backend startup, PostgreSQL connectivity and API availability inside Docker.

## 14. Git and Safety Rules

- Do not push directly to main.
- Do not force-push.
- Do not rewrite Git history.
- Do not delete branches without permission.
- Never commit secrets or .env files.
- Do not commit, push, merge or modify remote GitHub resources without my approval.
- Ask before destructive database operations.
- Never drop or reset the database without explicit permission.

## 15. Development Workflow

I am learning Spring Boot and backend development.

Therefore:

- Work feature by feature.
- Explain important technical decisions briefly.
- Keep implementation understandable.
- Inspect existing files before editing.
- Do not implement the entire backend in one operation.
- Do not add unnecessary dependencies.
- Run relevant tests after each feature.
- Update Swagger documentation when endpoints change.
- Update README when necessary.
- Before a major architecture or database change, explain the reason and wait for approval.

## 16. Recommended Implementation Order

1. Inspect the project and environment.
2. Review and approve the updated entity model.
3. Configure Spring Boot, PostgreSQL and Flyway.
4. Implement User and authentication without roles.
5. Implement LearningClass and ClassEnrollment.
6. Implement MasterTree CRUD inside owned classes.
8. Implement Skill CRUD.
9. Implement prerequisites and unlocking.
10. Implement QCM Quiz, Question and AnswerOption.
11. Implement QuizAttempt and AttemptAnswer.
12. Implement XP and badges.
13. Implement dashboards and statistics endpoints.
14. Implement CV verification features.
15. Complete security and ownership authorization.
16. Add tests and complete Swagger documentation.
17. Configure and verify Docker.

## 17. Important Agent Instructions

- Start with project inspection and planning.
- Do not generate all entities or features at once.
- Do not introduce user roles.
- Enforce one owned class per user.
- Require every MasterTree to belong to a class.
- A class can contain multiple MasterTrees.
- Do not confuse class ownership with user roles.
- Do not confuse class membership with resource ownership.
- Do not implement exams other than QCM.
- Preserve historical learning data.
- Ask for approval before major architecture or database changes.
- Explain important implementation decisions in beginner-friendly language.
