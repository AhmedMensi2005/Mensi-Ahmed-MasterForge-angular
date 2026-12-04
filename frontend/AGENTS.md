# MasterForge Frontend Rules

## Product and visual identity

MasterForge is a gamified learning platform for students and teachers. The interface should support skill development, progression, achievement, and academic trust.

Use the approved **Editorial Brutalism** direction and the global design tokens in `src/styles.css`:

- Graphite: `#171A1C`
- Dark surface: `#292F32`
- Secondary grey: `#596368`
- Electric lime: `#C5F467`
- Off-white: `#F2F4EF`
- Display font: Space Grotesk
- Interface font: Inter

Keep shared palette, typography, reset, and base styles in `src/styles.css`. Keep page-specific layout rules beside their page components. Do not add a full design playground or a large gallery of speculative UI declarations. If the user asks to compare a component, create a small, focused preview for that request and remove or retain it according to the user's direction.

Avoid generic dashboard templates, unnecessary gradients, excessive rounded corners or shadows, glass effects, decorative animation, and emoji as interface icons. Prefer clear hierarchy, purposeful components, responsive layouts, and accessible contrast and focus states.

## Angular architecture

- Use Angular NgModules; do not create standalone components.
- Keep the root module in `app.module.ts` and root routes in `app-routing.module.ts`.
- Organize features by domain under `src/app/features/`.
- Each navigation destination must have its own named page component and external HTML/CSS files.
- Use typed TypeScript, `@Input()` / `@Output()` for reusable component communication, services for shared logic, and Signals where suitable.
- Make layouts responsive and accessible. Use structural directives, reactive forms, and custom validators where the feature requires them.
- Keep components focused and avoid adding dependencies without a clear need.

## Current navigation structure

The learning feature is the primary application area. Its routes are nested under `/learning`:

- `/learning/master` — General Master
- `/learning/classes` — Classes
- `/learning/profile` — Profile

The root URL redirects to `/learning`, which redirects to the General Master page. Keep the navigation links and route paths aligned when adding or renaming a page.

## Workflow

1. Inspect the existing structure before editing.
2. Make one cohesive change at a time and briefly explain important decisions.
3. Preserve the NgModule architecture and existing project conventions.
4. Run relevant build or test commands when requested, and report their actual results.
5. Update documentation when a user-facing structure or setup changes.
6. Do not commit, push, merge, or change remote GitHub resources without explicit approval.
