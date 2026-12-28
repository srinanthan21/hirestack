ALTER TABLE jobs
ADD CONSTRAINT uq_jobs_company_id
UNIQUE (company_id, id);

ALTER TABLE candidates
ADD CONSTRAINT uq_candidates_company_id
UNIQUE (company_id, id);

CREATE TABLE applications (

    id BIGSERIAL PRIMARY KEY,

    company_id BIGINT NOT NULL,

    job_id BIGINT NOT NULL,

    candidate_id BIGINT NOT NULL,

    status VARCHAR(30) NOT NULL DEFAULT 'APPLIED',

    notes TEXT,

    created_by BIGINT NOT NULL,

    created_at TIMESTAMPTZ NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMPTZ NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_application_company
        FOREIGN KEY (company_id)
        REFERENCES companies(id),

    CONSTRAINT fk_application_job
        FOREIGN KEY (company_id, job_id)
        REFERENCES jobs(company_id, id),

    CONSTRAINT fk_application_candidate
        FOREIGN KEY (company_id, candidate_id)
        REFERENCES candidates(company_id, id),

    CONSTRAINT fk_application_creator
        FOREIGN KEY (company_id, created_by)
        REFERENCES memberships(company_id, user_id),

    CONSTRAINT unique_job_application
        UNIQUE (company_id, job_id, candidate_id),

    CONSTRAINT valid_application_status
        CHECK (status IN (
            'APPLIED',
            'SCREENING',
            'SHORTLISTED',
            'INTERVIEW',
            'HIRED',
            'REJECTED'
        ))
);

CREATE INDEX idx_applications_company
ON applications(company_id);

CREATE INDEX idx_applications_job
ON applications(company_id, job_id);

CREATE INDEX idx_applications_candidate
ON applications(company_id, candidate_id);

CREATE INDEX idx_applications_status
ON applications(company_id, status);