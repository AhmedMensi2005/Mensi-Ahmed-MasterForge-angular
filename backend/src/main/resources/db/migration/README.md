Flyway migrations are versioned SQL files applied in order:

- V1 creates users.
- V2 creates learning classes and enrollments.
- V3 creates class-scoped MasterTrees.
- V4 creates skills.
- V5 creates same-tree skill prerequisite links and their database constraints.
- V6 creates quizzes, questions and answer options (one Quiz per Skill).
- V7 creates learner progress and rewards: quiz attempts, submitted answers,
  earned skills (`user_skills`), badges and earned badges (`user_badges`).
- V8 preserves existing results: widens badge names, backfills one badge per
  existing final master skill, and enforces `passed = (score_percentage > 90)`.
- V9 seeds the public General Master catalog: a non-loginable system account
  owns the public "MasterForge Library" class, which contains five IT roadmaps
  with skills, prerequisite links, final-skill badges, and one QCM per skill.

## Historical data and deletion rules

- `quizzes.skill_id`, `quiz_attempts.quiz_id`, `attempt_answers.question_id`,
  `user_skills.skill_id` and `badges.master_skill_id` use `ON DELETE RESTRICT`.
  A Skill or Quiz that already has learner history therefore cannot be deleted
  silently; the service returns `409 Conflict` instead.
- Question and answer-option content is immutable once an attempt exists. The
  service rejects Quiz updates and deletions after the first attempt.
- The database check `ck_quiz_attempts_passed_threshold` guarantees that a
  passing attempt always means a score strictly greater than 90%, even if code
  is changed later.
- Unique constraints `uk_user_skills_user_skill` and
  `uk_user_badges_user_badge` prevent duplicate rewards for the same skill or
  badge, including under concurrent submissions.

Add later schema changes as new migrations; do not edit a migration that has
already been applied to a database.
