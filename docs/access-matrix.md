# HireStack - Authorization Matrix

| Operation | HR Admin | Recruiter | Interviewer |
|---|---|---|---|
| Manage company policy | Yes | No | No |
| Manage memberships | Yes | No | No |
| Create job openings | Yes | No | No |
| Update job openings | Yes | Assigned | No |
| View applications | Company | Assigned | Interview context only |
| Create applications | Yes | Assigned | No |
| Change application stage | Yes | Assigned | No |
| Schedule interviews | Yes | Assigned | No |
| View interviews | Company | Assigned | Own assignments |
| Submit feedback | No | No | Own assignments |
| View released feedback | Company | Assigned | Own permitted feedback |
| View unreleased feedback | No | No | Own feedback |
| View private resumes | Company | Assigned | No |
| View recruitment reports | Company | Assigned | No |
| Send simulated communication | Yes | Assigned | No |

## Authorization Rules

1. Every protected request requires authentication.
2. The user must belong to the requested company.
3. Recruiters can access only assigned openings.
4. Interviewers can access only assigned interviews.
5. Unreleased feedback remains private.
6. Cross-company access must be denied.
7. Ownership checks apply to detail, list and export APIs.
8. Unauthorized resources return a safe error response.
9. Candidate portal access is optional and not included
   in the initial backend.
