# HireStack - API Documentation

## Base URL

http://localhost:8080/api/v1

## Planned Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| POST | /auth/login | User authentication |
| GET | /companies | Accessible companies |
| POST | /companies/{companyId}/jobs | Create job |
| GET | /companies/{companyId}/jobs | List jobs |
| GET | /companies/{companyId}/jobs/{id} | Get job |
| PUT | /companies/{companyId}/jobs/{id} | Update job |
| DELETE | /companies/{companyId}/jobs/{id} | Archive job |
| POST | /companies/{companyId}/candidates | Create candidate |
| POST | /companies/{companyId}/applications | Create application |
| GET | /companies/{companyId}/applications | List applications |
| GET | /companies/{companyId}/applications/{id} | Application details |
| POST | /companies/{companyId}/applications/{id}/transitions | Change stage |
| GET | /companies/{companyId}/applications/{id}/history | Stage history |
| POST | /companies/{companyId}/interviews | Schedule interview |
| PUT | /companies/{companyId}/interviews/{id} | Reschedule interview |
| POST | /companies/{companyId}/interviews/{id}/cancel | Cancel interview |
| POST | /companies/{companyId}/interviews/{id}/feedback | Submit feedback |
| POST | /companies/{companyId}/communications | Simulate communication |
| GET | /companies/{companyId}/reports/funnel | Funnel report |
| GET | /companies/{companyId}/reports/time-to-hire | Hiring duration |
| GET | /companies/{companyId}/reports/sources | Source report |

## Example Application Request

POST /companies/1/applications

```json
{
  "candidateId": 101,
  "jobOpeningId": 201,
  "source": "JOB_PORTAL"
}
```

## Example Response

HTTP 201 Created

```json
{
  "id": 301,
  "candidateId": 101,
  "jobOpeningId": 201,
  "stage": "APPLIED",
  "version": 0
}
```

## HTTP Status Codes

- 200: Successful request
- 201: Resource created
- 204: Successful request without response body
- 400: Invalid input
- 401: Authentication required
- 403: Access forbidden
- 404: Resource not found
- 409: Conflict or stale update
- 500: Internal server error

## Error Response

```json
{
  "code": "INVALID_TRANSITION",
  "message": "The requested stage transition is not allowed.",
  "correlationId": "example-request-id",
  "details": []
}
```

## Pagination

Default page size: 20
Maximum page size: 100
Stable ordering: creation timestamp and ID

## Security and Retries

Protected APIs require authentication.
Company ownership and resource permissions are checked.
Stage transition and communication commands support
idempotency keys.

## Status

These are proposed API contracts.
Endpoints will be implemented and tested during development.
