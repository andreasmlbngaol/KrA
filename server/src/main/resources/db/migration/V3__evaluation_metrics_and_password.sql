-- =====================================================================
-- V3__evaluation_metrics_and_password.sql
--
-- Metrik evaluasi lanjutan (pisah tool nama vs argumen, instance accuracy,
-- akuisisi constraint multi-turn, efisiensi agregat) dan kolom
-- password_hash untuk hashing password (upgrade-on-login pada fase auth).
--
-- Sintaks ALTER sengaja dibuat kompatibel H2 dan PostgreSQL.
-- =====================================================================

ALTER TABLE evaluation_case
    ADD COLUMN expected_instance   text,
    ADD COLUMN scripted_turns      text,
    ADD COLUMN hidden_constraints  text;

ALTER TABLE evaluation_run
    ADD COLUMN arg_accuracy      numeric(5,4),
    ADD COLUMN instance_accuracy numeric(5,4),
    ADD COLUMN over_activation   integer NOT NULL DEFAULT 0,
    ADD COLUMN under_activation  integer NOT NULL DEFAULT 0,
    ADD COLUMN draft_valid       boolean,
    ADD COLUMN system_claimed    boolean NOT NULL DEFAULT false,
    ADD COLUMN validator_issues  integer NOT NULL DEFAULT 0,
    ADD COLUMN acquisition_score numeric(5,4),
    ADD COLUMN questions_asked   integer NOT NULL DEFAULT 0,
    ADD COLUMN duration_ms       bigint,
    ADD COLUMN llm_calls         integer,
    ADD COLUMN tool_calls        integer,
    ADD COLUMN total_tokens      bigint;

ALTER TABLE students
    ADD COLUMN password_hash varchar(100);
