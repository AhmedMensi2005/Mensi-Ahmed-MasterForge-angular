Flyway migrations are versioned SQL files applied in order. V1 creates users,
V2 creates learning classes and enrollments, and V3 creates class-scoped
MasterTrees, and V4 creates skills. Add later schema changes as new migrations; do not edit a migration
that has already been applied to a database.
