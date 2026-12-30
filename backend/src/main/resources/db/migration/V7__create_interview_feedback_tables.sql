CREATE TABLE interview_feedback (
    id BIGSERIAL PRIMARY KEY,

    interview_id BIGINT NOT NULL,
    technical_rating INTEGER NOT NULL,
    communication_rating INTEGER NOT NULL,
    overall_rating INTEGER NOT NULL,

    strengths TEXT NOT NULL,
    weaknesses TEXT,
    evidence TEXT NOT NULL,
    comments TEXT,

    recommendation VARCHAR(30) NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',

    version INTEGER NOT NULL DEFAULT 1,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    released_at TIMESTAMPTZ,

    CONSTRAINT fk_feedback_interview
        FOREIGN KEY (interview_id)
        REFERENCES interviews(id),

    CONSTRAINT uq_interview_feedback
        UNIQUE (interview_id),

    CONSTRAINT chk_technical_rating
        CHECK (technical_rating BETWEEN 1 AND 5),

    CONSTRAINT chk_communication_rating
        CHECK (communication_rating BETWEEN 1 AND 5),

    CONSTRAINT chk_overall_rating
        CHECK (overall_rating BETWEEN 1 AND 5),

    CONSTRAINT chk_recommendation
        CHECK (recommendation IN (
            'STRONG_HIRE',
            'HIRE',
            'HOLD',
            'NO_HIRE',
            'STRONG_NO_HIRE'
        )),

    CONSTRAINT chk_feedback_status
        CHECK (status IN (
            'DRAFT',
            'SUBMITTED',
            'RELEASED'
        ))
);

CREATE TABLE interview_feedback_history (
    id BIGSERIAL PRIMARY KEY,

    feedback_id BIGINT NOT NULL,
    version INTEGER NOT NULL,
    changed_by BIGINT NOT NULL,
    action VARCHAR(30) NOT NULL,
    feedback_snapshot JSONB NOT NULL,

    changed_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_history_feedback
        FOREIGN KEY (feedback_id)
        REFERENCES interview_feedback(id),

    CONSTRAINT fk_history_user
        FOREIGN KEY (changed_by)
        REFERENCES users(id)
);

CREATE INDEX idx_feedback_status
    ON interview_feedback(status);

CREATE INDEX idx_feedback_history
    ON interview_feedback_history(feedback_id);