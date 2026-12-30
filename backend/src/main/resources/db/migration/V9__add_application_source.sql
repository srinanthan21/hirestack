ALTER TABLE applications
ADD COLUMN source VARCHAR(50)
NOT NULL DEFAULT 'UNKNOWN';

ALTER TABLE applications
ADD CONSTRAINT chk_application_source
CHECK (source IN (
    'UNKNOWN',
    'LINKEDIN',
    'REFERRAL',
    'CAREER_PORTAL',
    'JOB_BOARD',
    'DIRECT'
));

CREATE INDEX idx_applications_company_source
ON applications(company_id, source);