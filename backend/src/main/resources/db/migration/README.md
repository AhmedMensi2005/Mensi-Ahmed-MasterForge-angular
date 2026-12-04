Flyway migrations are versioned SQL files applied in order:

- V1 creates users.
- V2 creates learning classes and enrollments.
- V3 creates class-scoped MasterTrees.
- V4 creates skills.
- V5 creates same-tree skill prerequisite links and their database constraints.

Add later schema changes as new migrations; do not edit a migration that has
already been applied to a database.
