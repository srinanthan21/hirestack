# HireStack - Entity Relationship Diagram

```mermaid
erDiagram
    COMPANY ||--o{ MEMBERSHIP : contains
    USER ||--o{ MEMBERSHIP : holds
    COMPANY ||--o{ JOB_OPENING : publishes
    COMPANY ||--o{ CANDIDATE : maintains
    JOB_OPENING ||--o{ RECRUITER_ASSIGNMENT : has
    MEMBERSHIP ||--o{ RECRUITER_ASSIGNMENT : receives
    JOB_OPENING ||--o{ APPLICATION : receives
    CANDIDATE ||--o{ APPLICATION : submits
    APPLICATION ||--o{ STAGE_EVENT : records
    APPLICATION ||--o{ INTERVIEW : schedules
    INTERVIEW ||--o{ PANEL_ASSIGNMENT : includes
    MEMBERSHIP ||--o{ PANEL_ASSIGNMENT : participates
    JOB_OPENING ||--o{ FEEDBACK_TEMPLATE : defines
    PANEL_ASSIGNMENT ||--o{ FEEDBACK : submits
    FEEDBACK_TEMPLATE ||--o{ FEEDBACK : structures
    FEEDBACK ||--o{ FEEDBACK_REVISION : records
    APPLICATION ||--o{ COMMUNICATION_EVENT : generates
    APPLICATION ||--o{ RESUME_METADATA : contains
    INTERVIEW ||--o{ INTERVIEW_EVENT : records
```

## Design Rules

- Each company has independent recruitment data.
- A user can have memberships in multiple companies.
- Recruiters manage assigned job openings.
- A candidate can apply to multiple job openings.
- Each application maintains an independent stage history.
- Interviewers must have valid company memberships.
- Feedback is linked to assigned interviews.
- Resume metadata remains private.
- Database constraints enforce company ownership.
- Duplicate applications for the same candidate and
  opening are rejected.
