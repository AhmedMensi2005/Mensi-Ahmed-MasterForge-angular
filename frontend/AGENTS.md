# MasterForge Frontend Rules

## Product and visual identity

MasterForge is a gamified learning platform for students and teachers. Support skill development, progression, achievement, and academic trust.

Use the approved Editorial Brutalism direction and global design tokens in `src/styles.css`:

- Graphite `#171A1C`; dark surface `#292F32`; secondary grey `#596368`.
- Electric lime `#C5F467`; off-white `#F2F4EF`.
- Space Grotesk for display text and Inter for interface text.

Keep shared tokens, typography, reset, and base styles in `src/styles.css`. Keep page-specific layout rules beside their page components. Do not add a full design playground or speculative component galleries. If asked to compare a component, make a focused, temporary preview page and follow the user's direction on what to retain.

Avoid generic dashboards, unnecessary gradients, excessive rounding or shadows, glass effects, decorative animation, and emoji icons. Keep interfaces readable, responsive, and accessible.

## Angular architecture

- Use NgModules, not standalone components.
- Keep root declarations in `app.module.ts` and root routes in `app-routing.module.ts`.
- Organize major features under `src/app/features/` and reusable UI in `src/app/shared/`.
- Give each navigation destination its own named page component with external HTML and CSS.
- Use typed TypeScript, `@Input()` / `@Output()` for reusable component communication, services for shared logic, and Signals where suitable.
- Use reactive forms and validation for form workflows. Do not imply authentication is real until it is connected to the backend.
- Avoid unused components and dependencies. Keep changes understandable and focused.

## Routes

- `/main/master` — General Master: public roadmap catalog with backend-driven search, progress-status and skill-count filters, sorting (most completed first by default), and a completion progress bar on each card. Each card opens the dedicated playable roadmap page.
- `/main/master/roadmaps/:masterTreeId` — Playable General Master roadmap with learner progress and skill selection.
- `/main/master/roadmaps/:masterTreeId/skills/:skillId/quiz` — Learner QCM attempt launched from General Master.
- `/main/myclass` — My Class, the authenticated user's owned-class workspace.
- `/main/classes` — Joined Classes, the learner's enrolled classes.
- `/main/classes/:classId` — Joined class details and SkillTrees.
- `/main/classes/:classId/skill-trees/:masterTreeId` — Learner SkillTree roadmap and progress.
- `/main/classes/:classId/skill-trees/:masterTreeId/skills/:skillId/quiz` — Learner QCM attempt for one skill.
- `/main/profile` — Profile with live learning KPIs, XP level progression, earned badges, and account settings forms for profile details and password changes.
- `/main/myclass/skill-trees/:id` — SkillTree workspace.
- `/auth/login` and `/auth/register` — client-side form previews only.

The root URL redirects to `/main/master`. Keep route definitions, links, and this list in sync.

## Workflow

1. Inspect before modifying.
2. Work in small, cohesive steps and explain important decisions briefly.
3. Preserve the NgModule architecture.
4. Build and run relevant tests when the user asks for verification; report actual results.
5. Update documentation when routes or setup change.
6. Never commit, push, merge, or change remote GitHub resources without explicit approval.
