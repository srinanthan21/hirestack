CREATE TABLE interviews (

    id BIGSERIAL PRIMARY KEY,

    company_id BIGINT NOT NULL,

    application_id BIGINT NOT NULL,

    interviewer_id BIGINT NOT NULL,

    interview_type VARCHAR(30) NOT NULL,

    scheduled_at TIMESTAMPTZ NOT NULL,

    duration_minutes INTEGER NOT NULL,

    meeting_link VARCHAR(1000),

    location VARCHAR(255),

    status VARCHAR(30) NOT NULL
        DEFAULT 'SCHEDULED',

    notes TEXT,

    created_by BIGINT NOT NULL,

    created_at TIMESTAMPTZ NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMPTZ NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_interview_application
        FOREIGN KEY (company_id, application_id)
        REFERENCES applications(company_id, id),

    CONSTRAINT fk_interview_interviewer
        FOREIGN KEY (company_id, interviewer_id)
        REFERENCES memberships(company_id, user_id),

    CONSTRAINT fk_interview_creator
        FOREIGN KEY (company_id, created_by)
        REFERENCES memberships(company_id, user_id),

    CONSTRAINT valid_interview_duration
        CHECK (duration_minutes BETWEEN 15 AND 480),

    CONSTRAINT valid_interview_type
        CHECK (interview_type IN (
            'ONLINE',
            'IN_PERSON',
            'PHONE'
        )),

    CONSTRAINT valid_interview_status
        CHECK (status IN (
            'SCHEDULED',
            'COMPLETED',
            'CANCELLED'
        )),

    CONSTRAINT valid_interview_details
        CHECK (
            (interview_type = 'ONLINE'
                AND NULLIF(TRIM(meeting_link), '') IS NOT NULL)
            OR
            (interview_type = 'IN_PERSON'
                AND NULLIF(TRIM(location), '') IS NOT NULL)
            OR
            interview_type = 'PHONE'
        )
);

CREATE INDEX idx_interviews_company
ON interviews(company_id);

CREATE INDEX idx_interviews_application
ON interviews(company_id, application_id);

CREATE INDEX idx_interviews_interviewer
ON interviews(company_id, interviewer_id);

CREATE INDEX idx_interviews_scheduled_at
ON interviews(company_id, scheduled_at);

CREATE INDEX idx_interviews_status
ON interviews(company_id, status);