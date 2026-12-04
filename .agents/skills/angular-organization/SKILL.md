---
name: angular-organization
description: Audits, organizes, cleans, and maintains Angular frontend project structures. Use when creating, moving, renaming, or removing Angular files, organizing API services, cleaning unused code, or improving frontend maintainability.
---

# Angular Organization Skill

## Purpose

Maintain a clean, consistent, and maintainable Angular frontend architecture.

This skill defines how to organize files, services, components, models, and shared functionality.

Apply these rules when:
- Cleaning an existing Angular project.
- Adding new features.
- Creating components or services.
- Moving or renaming files.
- Removing unused code.
- Reviewing frontend architecture.
- Refactoring project structure.

## 1. General principles

1. Inspect the existing architecture before making changes.
2. Follow established project conventions.
3. Prefer simple and predictable structures.
4. Avoid duplicate files and responsibilities.
5. Keep components focused on presentation and interaction.
6. Keep API communication inside Angular services.
7. Reuse shared components and utilities.
8. Avoid unnecessary abstractions.
9. Never delete uncertain files.
10. Preserve existing functionality.

## 2. Angular architecture

Unless the project explicitly specifies otherwise, use a feature-based architecture.

For projects using traditional NgModules:

```text
src/app/
├── core/
│   ├── guards/
│   ├── interceptors/
│   └── services/
│
├── shared/
│   ├── components/
│   ├── directives/
│   ├── pipes/
│   └── shared.module.ts
│
├── features/
│   ├── feature-name/
│   │   ├── components/
│   │   ├── pages/
│   │   ├── models/
│   │   └── ...
│
├── app-routing.module.ts
├── app.module.ts
└── app.component.ts
```

Do not migrate a traditional NgModule application to standalone components unless explicitly requested.

## 3. API services

All shared API services must be located in:

`src/app/core/services/`

Examples:

```text
core/services/
├── auth.service.ts
├── class.service.ts
├── skill.service.ts
├── skill-tree.service.ts
└── user.service.ts
```

Rules:
- One service should have a clear responsibility.
- Use Angular HttpClient for HTTP requests.
- Keep API calls out of components.
- Use dependency injection.
- Reuse existing services.
- Avoid duplicate API implementations.
- Handle HTTP errors consistently with the project's existing conventions.
- Do not put component-specific UI logic inside API services.

When creating a new API service, check whether an existing service already handles the same domain.

## 4. Components

Organize components according to their responsibility.

Feature-specific components belong to their feature folder.

Reusable components belong to:

`src/app/shared/components/`

Every component should use separate files:

```text
example/
├── example.component.ts
├── example.component.html
├── example.component.css
└── example.component.spec.ts
```

Rules:
- Keep components small and focused.
- Use @Input() and @Output() for component communication when appropriate.
- Use services for shared business logic.
- Do not put API request implementations inside components.
- Avoid components that manage unrelated features.
- Do not create unnecessary wrapper components.

## 5. Models and interfaces

Keep models and interfaces separate from API services and components.

Prefer feature-specific models when they belong to one feature.

Use shared models only when they are genuinely reused across multiple features.

Avoid duplicate definitions of the same API DTO.

Do not introduce unnecessary interfaces for simple values.

## 6. Shared functionality

Use the following locations:

| Type | Location |
|---|---|
| API services | `core/services/` |
| Guards | `core/guards/` |
| Interceptors | `core/interceptors/` |
| Reusable components | `shared/components/` |
| Shared pipes | `shared/pipes/` |
| Shared directives | `shared/directives/` |
| Feature components | `features/<feature>/components/` |
| Feature pages | `features/<feature>/pages/` |
| Feature models | `features/<feature>/models/` |

Do not move feature-specific code into shared folders simply to make it appear reusable.

## 7. File naming

Follow Angular naming conventions consistently.

Examples:
- `class.service.ts`
- `skill-tree.service.ts`
- `class.model.ts`
- `skill-tree.model.ts`
- `my-class-page.component.ts`
- `skill-details-panel.component.ts`

Use kebab-case for file and folder names.

Avoid vague names such as:
- `helper.ts`
- `common.ts`
- `utils2.ts`
- `new-component.ts`

Prefer names that explain the file's responsibility.

## 8. Unused and empty files

Before deleting a file:
1. Search for imports and references.
2. Check Angular module declarations.
3. Check routing configurations.
4. Check component selectors.
5. Check HTML and CSS references.
6. Check test and build configuration.
7. Check whether it is loaded dynamically.

Do not assume that a file is unused because it has no direct TypeScript imports.

Delete a file only when it is confirmed unnecessary.

Remove empty directories after confirming they have no intended purpose.

Do not delete configuration files, test files, assets, or entry points without verifying their role.

If uncertain, keep the file and report it.

## 9. Imports and dependencies

- Remove unused imports.
- Fix broken relative paths after moving files.
- Avoid circular dependencies.
- Avoid importing from another feature's internal implementation when a public shared interface is more appropriate.
- Do not add dependencies for functionality that already exists.
- Do not reorganize dependencies without a reason.

## 10. Refactoring rules

When refactoring:
- Preserve existing behavior.
- Keep changes focused.
- Avoid rewriting working components without a reason.
- Avoid combining unrelated services.
- Avoid creating excessive abstraction layers.
- Do not modify backend contracts unless explicitly requested.
- Do not change UI behavior during a structure-only cleanup.

## 11. Verification

After structural changes:
- Run the Angular build.
- Run existing tests.
- Run linting if available.
- Check route configuration.
- Check imports and module declarations.
- Report failures accurately.

Never claim that the application works without running the relevant checks.

## 12. Safe working process

For large cleanup tasks, work in checkpoints:

1. Audit and propose.
2. Organize services.
3. Organize components and feature folders.
4. Remove confirmed unused files and empty folders.
5. Clean imports and duplicated code.
6. Build and test.

After each checkpoint:
- Summarize changes.
- List modified and deleted files.
- Explain verification results.
- Wait for approval before continuing.

For small tasks, apply the relevant rules directly without unnecessary ceremony.