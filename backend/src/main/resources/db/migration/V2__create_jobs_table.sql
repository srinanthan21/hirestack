CREATE TABLE jobs (
    id BIGSERIAL PRIMARY KEY,

    company_id BIGINT NOT NULL,

    title VARCHAR(150) NOT NULL,

    description TEXT NOT NULL,

    location VARCHAR(150) NOT NULL,

    employment_type VARCHAR(30) NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',

    created_by BIGINT NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_job_company
        FOREIGN KEY (company_id)
        REFERENCES companies(id),

    CONSTRAINT fk_job_creator
        FOREIGN KEY (company_id, created_by)
        REFERENCES memberships(company_id, user_id),

    CONSTRAINT valid_job_status
        CHECK (status IN (
            'DRAFT',
            'OPEN',
            'CLOSED'
        )),

    CONSTRAINT valid_employment_type
        CHECK (employment_type IN (
            'FULL_TIME',
            'PART_TIME',
            'CONTRACT',
            'INTERNSHIP'
        ))
);

CREATE INDEX idx_jobs_company
ON jobs(company_id);

CREATE INDEX idx_jobs_company_status
ON jobs(company_id, status);