# MasterForge Kanban backlog

Project name: Suivi du projet - MasterForge

Use these exact status columns: Backlog, À faire, En cours, En revue, Terminé.
Create one GitHub Issue per item and add it to the Project. Assign Ahmed Mensi
as responsible; set deadlines only when an actual deadline is agreed.

| ID | Issue title | Scope / acceptance criteria | Status |
| --- | --- | --- | --- |
| MF-01 | Confirm requirements and acceptance criteria | Map university requirements to testable criteria; list open decisions. | Terminé |
| MF-02 | Approve visual direction and design system | Compare palette, typography, charts, icons and reusable component examples; record choices. | En revue |
| MF-03 | Define database model and migrations | Model users/roles, classes, skills/prerequisites, QCMs/attempts, XP and badges; add Flyway migrations. | Backlog |
| MF-04 | Create Spring Boot API foundation | Maven app, environment configuration, validation, OpenAPI and health endpoint. | Backlog |
| MF-05 | Implement class CRUD | PostgreSQL REST CRUD, validation, documented responses and tests. | Backlog |
| MF-06 | Implement skills and prerequisite tree | Skill CRUD and prerequisite relationships; reject cycles; expose ordered path data. Backend skill/prerequisite API and roadmap deletion rewiring are implemented; full acceptance review remains pending. | En cours |
| MF-07 | Implement QCM and attempt flows | Manage questions and attempts; validate answers; return score and completion result. | Backlog |
| MF-08 | Implement XP and achievement rules | Award XP and badges from verified completion; cover rules with tests. | Backlog |
| MF-09 | Implement authentication and roles | Registration/sign-in, password handling, student/professor authorization, guards and API security. | Backlog |
| MF-10 | Build Angular shell and auth screens | NgModule routes, responsive learner navigation, validated sign-in/register forms. | À faire |
| MF-11 | Build learner skills and tree experience | Skill listing, prerequisite-locked path, completion feedback and badge state from API. | Backlog |
| MF-12 | Build class browsing and enrollment | Class listing/detail and enroll/withdraw flow with route parameters. | Backlog |
| MF-13 | Build learner profile and progress | Profile, XP, earned badges, completed skills and progress history. | Backlog |
| MF-14 | Build professor class and QCM management | Create/update classes, skill trees and QCM content with role-aware UI. | Backlog |
| MF-15 | Add dashboards and reporting | Student and professor summaries; use the chart choice approved in MF-02. | Backlog |
| MF-16 | Add CV export and skill verification | Export earned skills and provide a verifiable public record where required. | Backlog |
| MF-17 | Add automated tests | Unit tests for a service and component, API CRUD/validation tests, and end-to-end smoke path. | Backlog |
| MF-18 | Verify Docker Compose workflow | Compose builds and starts PostgreSQL, API, and UI; verify inter-container API access. | Backlog |
| MF-19 | Complete project documentation and sources | README startup/config/architecture/Swagger screenshot, API and design decisions. | Backlog |
| MF-20 | Prepare final report | Explain requirements, design, data model, implementation, tests and limitations. | Backlog |
| MF-21 | Prepare final presentation | Create a concise demo and rehearse the individual explanation. | Backlog |

## Create the board on GitHub

1. Open the repository and choose Projects, then New project, then Board.
2. Name it Suivi du projet - MasterForge.
3. Set the Status field options to Backlog, À faire, En cours, En revue, and
   Terminé.
4. Create an Issue for each row. Put its scope and acceptance criteria,
   responsible person (Ahmed Mensi), status, dependencies, and any agreed
   deadline in the description.
5. Add every Issue to the board and set the status listed above.
6. Create an issue-linked feature branch for implementation (for example,
   feature/skill-tree or feature/authentication), then use a pull request to
   review and integrate it into main. Do not push directly to main.

No GitHub Issues or Project have been created; this is the local planning
document to review and copy into GitHub.
