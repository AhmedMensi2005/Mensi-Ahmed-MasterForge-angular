# MasterForge Backend — Agent Instructions

## 1. Project Context

MasterForge is an individual university project: a gamified learning platform based on independent learning paths (MasterTrees), skills, QCM exams, XP, badges and verified skills.

The backend exposes a REST API consumed by the Angular frontend.

The backend is responsible for:

- User registration and management.
- Class creation and invitations.
- Class enrollment and membership.
- Independent MasterTree creation and management.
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
- Any user can create classes.
- Any user can create multiple MasterTrees.
- Users can join classes created by other users.
- Users manage the resources they own.

**Classes**

- A user can create multiple classes.
- A class has one owner (its creator).
- The owner can invite other users to join.
- Users can participate in multiple classes.
- A class can contain multiple MasterTrees.
- Class membership does not automatically grant ownership of its MasterTrees.

**MasterTrees**

- MasterTrees are independent learning paths.
- A MasterTree can exist without belonging to a class.
- A user can create multiple MasterTrees.
- Each MasterTree belongs to one creator.
- A MasterTree contains multiple skills.
- Each skill can have prerequisites and an associated QCM exam.
- A MasterTree can optionally be associated with a class.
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

- Controller: HTTP requests and responses only.
- Service: business logic and validation of business rules.
- Repository: database access.
- Entity: JPA persistence model.
- DTO: API request and response models.
- Mapper: entity-to-DTO conversion.
- Exception: centralized error handling.
- Config: application configuration.
- Enums: controlled values.

Rules:

- Never put business logic in controllers.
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
- ClassInvitation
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

- A User can create multiple LearningClass records.
- Each LearningClass has exactly one owner (creator).
- A User can join multiple classes.
- A LearningClass has multiple enrolled users.
- A class owner can invite other users.
- Prevent duplicate enrollment.
- The class owner is not a special user role; ownership is a relationship.

**User and MasterTree**

- A User can create multiple MasterTrees.
- Each MasterTree has exactly one creator.
- A MasterTree can exist independently of a LearningClass.
- A MasterTree can optionally belong to one LearningClass.
- A LearningClass can contain multiple MasterTrees.
- A MasterTree contains multiple Skills.

**Skills**

- A MasterTree contains multiple Skill records.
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
- A Skill cannot be its own prerequisite.
- Every MasterTree must have one creator.
- A MasterTree can have a nullable class_id.
- A LearningClass must have exactly one owner.
- ClassEnrollment must prevent duplicate memberships.
- ClassInvitation codes must be unique.
- Prevent duplicate rewards for the same achievement or attempt.

Use appropriate foreign keys, indexes, nullability and deletion rules.

Do not cascade-delete historical attempts, XP transactions or earned badges without an explicit business decision.

## 5. Enums

Use Java enums for controlled values.

Suggested enums:

**Visibility**

- PUBLIC
- PRIVATE

**EnrollmentStatus**

- PENDING
- ACCEPTED
- REJECTED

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

### Class invitations and enrollment

- POST /api/classes/{id}/invitations
- POST /api/classes/join
- GET /api/classes/{id}/members
- DELETE /api/classes/{id}/members/{userId}

### MasterTrees

- GET /api/mastertrees
- GET /api/mastertrees/{id}
- POST /api/mastertrees
- PUT /api/mastertrees/{id}
- DELETE /api/mastertrees/{id}

Allow filtering MasterTrees by:

- Creator.
- Class.
- Visibility.

A MasterTree without a class must remain accessible as an independent learning path.

### Skills

- GET /api/skills
- GET /api/skills/{id}
- POST /api/skills
- PUT /api/skills/{id}
- DELETE /api/skills/{id}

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
- A user can create multiple classes and MasterTrees.
- A user owns the classes and MasterTrees they create.
- Only the owner can modify or delete their resources.
- Other users can access resources according to their visibility and membership.
- Never trust a user ID sent by the frontend to determine ownership.
- Determine the authenticated user from the security context when authentication is implemented.

### Classes

- Any authenticated user can create a class.
- The creator automatically becomes the class owner.
- A class can be public or private.
- Private classes use invitation codes.
- The owner can invite other users.
- Students and professors are not separate roles; all participants are simply class members.
- Users can join eligible classes.
- Prevent duplicate enrollment.
- Only the owner can manage class settings and invitations.
- Class membership does not automatically grant permission to edit the class.

### MasterTrees

- Any authenticated user can create MasterTrees.
- A user can create multiple MasterTrees.
- A MasterTree can exist independently of a class.
- A MasterTree can optionally belong to a class.
- A MasterTree must have one creator.
- The creator manages its skills, prerequisites and quizzes.
- Other users can follow public MasterTrees.
- Private MasterTrees require appropriate access.
- Deleting a class must not automatically delete independent MasterTrees or historical learning progress.
- Define an explicit policy for MasterTrees associated with a deleted class.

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
- Class invitations.
- Class enrollment.
- Duplicate enrollment prevention.
- MasterTree CRUD.
- Independent MasterTree creation.
- Multiple MasterTrees per user.
- MasterTree-class association.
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
6. Implement ClassInvitation.
7. Implement MasterTree CRUD, supporting independent and class-associated MasterTrees.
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
- Do not assume MasterTrees must belong to classes.
- Do not assume classes can only contain one MasterTree.
- Do not confuse class ownership with user roles.
- Do not confuse class membership with resource ownership.
- Do not implement exams other than QCM.
- Preserve historical learning data.
- Ask for approval before major architecture or database changes.
- Explain important implementation decisions in beginner-friendly language.