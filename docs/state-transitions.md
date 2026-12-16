# HireStack - Application State Transitions

## Application Stages

- APPLIED
- SCREENING
- INTERVIEW
- OFFER
- HIRED
- REJECTED
- WITHDRAWN

## Workflow

```mermaid
stateDiagram-v2
    [*] --> APPLIED
    APPLIED --> SCREENING
    SCREENING --> INTERVIEW
    INTERVIEW --> OFFER
    OFFER --> HIRED

    APPLIED --> REJECTED
    SCREENING --> REJECTED
    INTERVIEW --> REJECTED
    OFFER --> REJECTED

    APPLIED --> WITHDRAWN
    SCREENING --> WITHDRAWN
    INTERVIEW --> WITHDRAWN
    OFFER --> WITHDRAWN

    REJECTED --> SCREENING: HR reopening
    HIRED --> [*]
    WITHDRAWN --> [*]
```

## Transition Rules

- Every stage change requires an authorized actor.
- Every transition requires a reason.
- Stage changes and audit events are saved atomically.
- Moving to INTERVIEW requires a scheduled interview.
- Moving to OFFER requires a completed interview
  and released feedback.
- Moving to HIRED requires a recorded human decision.
- HIRED and WITHDRAWN are terminal states.
- Only HR admins can reopen rejected applications.
- Reopening requires a reason and a new audit event.
- Optimistic locking prevents stale updates.
- Repeated commands use idempotency keys.
- Simulated communication does not change hiring status.

## Audit History

Each stage event records:

- Application ID
- Previous stage
- New stage
- Actor ID
- Timestamp
- Reason
- Request identifier
- Application version
