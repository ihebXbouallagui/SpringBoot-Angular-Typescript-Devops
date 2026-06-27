-- Migration: drop submission table
-- Run this migration manually or using your migration tool (Flyway/Liquibase)

DROP TABLE IF EXISTS submission;

-- Optionally, remove any foreign key constraints referencing submission before dropping.
-- ALTER TABLE score DROP CONSTRAINT IF EXISTS fk_score_submission;
