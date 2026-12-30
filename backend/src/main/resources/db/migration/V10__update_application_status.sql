ALTER TABLE applications
DROP CONSTRAINT IF EXISTS valid_application_status;

ALTER TABLE applications
ADD CONSTRAINT valid_application_status
CHECK (
    status IN (
        'APPLIED',
        'SCREENING',
        'SHORTLISTED',
        'INTERVIEW',
        'OFFER',
        'HIRED',
        'REJECTED',
        'WITHDRAWN'
    )
);

ALTER TABLE application_status_history
DROP CONSTRAINT IF EXISTS valid_old_status;

ALTER TABLE application_status_history
ADD CONSTRAINT valid_old_status
CHECK (
    old_status IN (
        'APPLIED',
        'SCREENING',
        'SHORTLISTED',
        'INTERVIEW',
        'OFFER',
        'HIRED',
        'REJECTED',
        'WITHDRAWN'
    )
);

ALTER TABLE application_status_history
DROP CONSTRAINT IF EXISTS valid_new_status;

ALTER TABLE application_status_history
ADD CONSTRAINT valid_new_status
CHECK (
    new_status IN (
        'APPLIED',
        'SCREENING',
        'SHORTLISTED',
        'INTERVIEW',
        'OFFER',
        'HIRED',
        'REJECTED',
        'WITHDRAWN'
    )
);