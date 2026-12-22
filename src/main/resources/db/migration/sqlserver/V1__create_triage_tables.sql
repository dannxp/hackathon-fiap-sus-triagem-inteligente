CREATE TABLE encounters (
    id UNIQUEIDENTIFIER NOT NULL PRIMARY KEY,
    patient_reference NVARCHAR(100) NOT NULL,
    chief_complaint NVARCHAR(1000) NOT NULL,
    suggested_priority NVARCHAR(2) NOT NULL,
    priority NVARCHAR(2) NOT NULL,
    rationale NVARCHAR(300) NOT NULL,
    status NVARCHAR(20) NOT NULL,
    created_at DATETIME2 NOT NULL,
    updated_at DATETIME2 NOT NULL
);

CREATE INDEX idx_encounters_queue
    ON encounters (status, priority, created_at);

CREATE TABLE priority_reviews (
    id UNIQUEIDENTIFIER NOT NULL PRIMARY KEY,
    encounter_id UNIQUEIDENTIFIER NOT NULL
        CONSTRAINT fk_priority_reviews_encounter REFERENCES encounters (id),
    previous_priority NVARCHAR(2) NOT NULL,
    new_priority NVARCHAR(2) NOT NULL,
    reviewer_reference NVARCHAR(100) NOT NULL,
    reason NVARCHAR(500) NOT NULL,
    reviewed_at DATETIME2 NOT NULL
);

CREATE INDEX idx_priority_reviews_encounter
    ON priority_reviews (encounter_id, reviewed_at);
