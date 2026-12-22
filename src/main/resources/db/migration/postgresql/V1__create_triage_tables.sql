CREATE TABLE encounters (
    id UUID PRIMARY KEY,
    patient_reference VARCHAR(100) NOT NULL,
    chief_complaint VARCHAR(1000) NOT NULL,
    suggested_priority VARCHAR(2) NOT NULL,
    priority VARCHAR(2) NOT NULL,
    rationale VARCHAR(300) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_encounters_queue
    ON encounters (status, priority, created_at);

CREATE TABLE priority_reviews (
    id UUID PRIMARY KEY,
    encounter_id UUID NOT NULL REFERENCES encounters (id),
    previous_priority VARCHAR(2) NOT NULL,
    new_priority VARCHAR(2) NOT NULL,
    reviewer_reference VARCHAR(100) NOT NULL,
    reason VARCHAR(500) NOT NULL,
    reviewed_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_priority_reviews_encounter
    ON priority_reviews (encounter_id, reviewed_at);
