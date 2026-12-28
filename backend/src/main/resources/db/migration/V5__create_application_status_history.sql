ALTER TABLE applications
ADD CONSTRAINT uq_applications_company_id
UNIQUE (company_id, id);

CREATE TABLE application_status_history (

    id BIGSERIAL PRIMARY KEY,

    company_id BIGINT NOT NULL,

    application_id BIGINT NOT NULL,

    old_status VARCHAR(30) NOT NULL,

    new_status VARCHAR(30) NOT NULL,

    changed_by BIGINT NOT NULL,

    remarks TEXT,

    changed_at TIMESTAMPTZ NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_history_application
        FOREIGN KEY (company_id, application_id)
        REFERENCES applications(company_id, id),

    CONSTRAINT fk_history_user
        FOREIGN KEY (company_id, changed_by)
        REFERENCES memberships(company_id, user_id),

    CONSTRAINT valid_old_status
        CHECK (old_status IN (
            'APPLIED',
            'SCREENING',
            'SHORTLISTED',
            'INTERVIEW',
            'HIRED',
            'REJECTED'
        )),

    CONSTRAINT valid_new_status
        CHECK (new_status IN (
            'APPLIED',
            'SCREENING',
            'SHORTLISTED',
            'INTERVIEW',
            'HIRED',
            'REJECTED'
        )),

    CONSTRAINT different_application_status
        CHECK (old_status <> new_status)
);

CREATE INDEX idx_history_application
ON application_status_history(
    company_id, application_id
);