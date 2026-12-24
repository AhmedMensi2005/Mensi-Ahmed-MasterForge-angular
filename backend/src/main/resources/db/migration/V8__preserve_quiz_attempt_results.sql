ALTER TABLE badges ALTER COLUMN name TYPE VARCHAR(150);

INSERT INTO badges (master_skill_id, name, description)
SELECT id, title, description
FROM skills
WHERE is_final_master_skill = TRUE
ON CONFLICT (master_skill_id) DO NOTHING;

ALTER TABLE quiz_attempts
    ADD CONSTRAINT ck_quiz_attempts_passed_threshold
    CHECK (passed = (score_percentage > 90));
