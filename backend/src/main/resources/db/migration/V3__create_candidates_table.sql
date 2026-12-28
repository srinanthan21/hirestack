CREATE TABLE candidates (

    id BIGSERIAL PRIMARY KEY,

    company_id BIGINT NOT NULL,

    full_name VARCHAR(150) NOT NULL,

    email VARCHAR(150) NOT NULL,

    phone VARCHAR(20),

    location VARCHAR(150),

    skills TEXT,

    experience_years INTEGER NOT NULL DEFAULT 0,

    resume_file_name VARCHAR(255),

    created_by BIGINT NOT NULL,

    created_at TIMESTAMPTZ NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMPTZ NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_candidate_company
        FOREIGN KEY (company_id)
        REFERENCES companies(id),

    CONSTRAINT fk_candidate_creator
        FOREIGN KEY (company_id, created_by)
        REFERENCES memberships(company_id, user_id),

    CONSTRAINT unique_candidate_email
        UNIQUE (company_id, email),

    CONSTRAINT valid_experience
        CHECK (experience_years >= 0)
);

CREATE INDEX idx_candidates_company
ON candidates(company_id);

CREATE INDEX idx_candidates_name
ON candidates(company_id, full_name);