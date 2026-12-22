DROP INDEX idx_encounters_queue ON encounters;
DROP INDEX idx_priority_reviews_encounter ON priority_reviews;

ALTER TABLE encounters ALTER COLUMN created_at DATETIMEOFFSET(6) NOT NULL;
ALTER TABLE encounters ALTER COLUMN updated_at DATETIMEOFFSET(6) NOT NULL;
ALTER TABLE priority_reviews ALTER COLUMN reviewed_at DATETIMEOFFSET(6) NOT NULL;

CREATE INDEX idx_encounters_queue
    ON encounters (status, priority, created_at);

CREATE INDEX idx_priority_reviews_encounter
    ON priority_reviews (encounter_id, reviewed_at);
