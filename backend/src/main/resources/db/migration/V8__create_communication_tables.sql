CREATE TABLE communication_drafts (
    id BIGSERIAL PRIMARY KEY,

    company_id BIGINT NOT NULL,
    application_id BIGINT NOT NULL,

    communication_type VARCHAR(30) NOT NULL
        CHECK (communication_type IN (
            'INTERVIEW_INVITATION',
            'OFFER',
            'REJECTION',
            'GENERAL'
        )),

    subject VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT'
        CHECK (status IN (
            'DRAFT',
            'DELIVERED'
        )),

    created_by BIGINT NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    delivered_at TIMESTAMPTZ,

    CONSTRAINT fk_communication_company
        FOREIGN KEY (company_id)
        REFERENCES companies(id),

    CONSTRAINT fk_communication_application
        FOREIGN KEY (application_id)
        REFERENCES applications(id),

    CONSTRAINT fk_communication_creator
        FOREIGN KEY (created_by)
        REFERENCES users(id),

    UNIQUE (company_id, id)
);

CREATE TABLE communication_events (
    id BIGSERIAL PRIMARY KEY,

    company_id BIGINT NOT NULL,
    communication_id BIGINT NOT NULL,

    retry_key VARCHAR(100) NOT NULL,

    event_type VARCHAR(30) NOT NULL
        CHECK (event_type IN (
            'SIMULATED_DELIVERY',
            'SIMULATED_FAILURE'
        )),

    event_message TEXT,

    performed_by BIGINT NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_event_communication
        FOREIGN KEY (company_id, communication_id)
        REFERENCES communication_drafts(company_id, id),

    CONSTRAINT fk_event_user
        FOREIGN KEY (performed_by)
        REFERENCES users(id),

    UNIQUE (company_id, retry_key)
);

CREATE INDEX idx_communication_application
    ON communication_drafts(company_id, application_id);

CREATE INDEX idx_communication_events
    ON communication_events(communication_id);