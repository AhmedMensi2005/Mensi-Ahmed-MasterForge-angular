# MasterForge Frontend Rules

## Design philosophy
MasterForge should feel like a polished educational product,
not a generic admin dashboard or an AI-generated template.

The visual identity should communicate:
- Learning and mastery.
- Progression and achievement.
- Skill development.
- Trust and academic professionalism.

## Avoid generic AI design
Avoid:
- Unnecessary purple gradients.
- Generic dashboard templates.
- Repeated identical cards everywhere.
- Excessive rounded corners and shadows.
- Unnecessary glassmorphism.
- Random decorative gradients.
- Emoji used as interface icons.
- Excessive animations.
- Default typography without approval.

Every visual element must have a purpose.

## Mandatory design approval
Before implementing the actual application interface:

1. Present at least three distinct visual directions.
2. Present typography comparisons.
3. Present chart-library comparisons.
4. Present icon-library options.
5. Build a design playground with test components.
6. Wait for my explicit approval.

Never choose the final typography, chart library, icon library,
or visual direction without asking me.

## Design playground
Create a temporary Angular route: /design-playground.

It must include:
- Buttons and form controls.
- Inputs, selects and validation states.
- Skill cards and skill-tree nodes.
- XP indicators and progress bars.
- Achievement badges.
- Tables and statistics.
- Empty, loading and error states.
- Student dashboard preview.
- Professor dashboard preview.
- QCM interface preview.
- Typography specimens.
- Chart comparisons using equivalent sample data.

Use mock data only. Do not connect to the backend yet.

## Typography
Compare several suitable typefaces.
Show headings, paragraphs, labels, numbers and dashboard statistics.
Do not finalize or install a typography choice before approval.

## Charts
Compare:
- Apache ECharts.
- Chart.js.
- ngx-charts.

Demonstrate equivalent examples:
- Score evolution.
- Performance by skill.
- Class completion.
- Competency profile.

Do not install the final chart dependency before approval.
Use lightweight previews if necessary.

## Angular rules
- Respect the existing NgModule architecture.
- Use reusable components.
- Use @Input and @Output where appropriate.
- Use typed TypeScript.
- Use Angular Signals for suitable state.
- Keep components focused and maintainable.
- Make layouts responsive and accessible.

## Final design gate
After completing the playground, stop.
Present the options and wait for my approval.
Do not start implementing the final application screens.


## Angular Architecture — Mandatory Project Structure

Use the traditional Angular architecture based on **NgModules**.

Do NOT use standalone components. Do NOT use the standalone application structure.

Follow this component structure for every component:

    component-name/
    ├── component-name.component.ts
    ├── component-name.component.html
    ├── component-name.component.css
    └── component-name.component.spec.ts

Each component must have separate files for:
- TypeScript logic (`.component.ts`)
- HTML template (`.component.html`)
- CSS styling (`.component.css`)
- Unit tests (`.component.spec.ts`)

### Main application structure

    src/
    ├── app/
    │   ├── core/
    │   ├── shared/
    │   ├── features/
    │   ├── app-routing.module.ts
    │   ├── app.component.ts
    │   ├── app.component.html
    │   ├── app.component.css
    │   ├── app.component.spec.ts
    │   └── app.module.ts
    ├── assets/
    ├── index.html
    ├── main.ts
    └── styles.css

### Feature organization

Organize components by feature, rather than putting every component in one folder.

Example:

    app/
    ├── features/
    │   ├── home/
    │   │   ├── home.component.ts
    │   │   ├── home.component.html
    │   │   ├── home.component.css
    │   │   └── home.component.spec.ts
    │   ├── classes/
    │   │   ├── components/
    │   │   ├── pages/
    │   │   ├── services/
    │   │   └── classes.module.ts
    │   ├── skills/
    │   ├── skill-tree/
    │   ├── quizzes/
    │   ├── achievements/
    │   ├── leaderboard/
    │   ├── dashboard/
    │   └── cv-export/
    ├── core/
    │   ├── services/
    │   ├── guards/
    │   └── interceptors/
    ├── shared/
    │   ├── components/
    │   ├── pipes/
    │   └── shared.module.ts
    ├── app-routing.module.ts
    └── app.module.ts

### Important rules

1. Use `app.module.ts` as the root Angular module.
2. Use feature modules for major application features.
3. Declare components and pipes in the appropriate NgModule.
4. Import and export shared components through SharedModule when appropriate.
5. Use `app-routing.module.ts` for application routing.
6. Use lazy-loaded feature modules where appropriate.
7. Use `@Input()` and `@Output()` for component communication.
8. Use Angular services and dependency injection for business logic and API calls.
9. Use Angular Signals where appropriate for state management.
10. Every component must use external HTML and CSS files.
11. Never create standalone components.
12. Keep the naming convention consistent with the professor's example.

Before generating the Angular project, verify that the Angular CLI version and generated configuration support this architecture.