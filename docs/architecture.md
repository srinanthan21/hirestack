# HireStack - System Architecture

## 1. Project Overview

HireStack is an Applicant Tracking System designed to manage
job openings, candidate applications, recruitment stages,
interview scheduling, feedback and recruitment analytics.

## 2. Architecture

The application follows a modular monolith architecture
with a layered backend.

## 3. Technology Stack

- Java 25 LTS
- Spring Boot
- Spring Web
- Spring Security
- Spring Data JPA
- PostgreSQL
- Flyway
- Maven Wrapper
- Bean Validation
- JUnit
- React (Optional Frontend)
- Git and GitHub

Exact dependency versions will be recorded after
compatibility verification.

## 4. Application Layers

### Presentation Layer
REST controllers and request/response DTOs.

### Security Layer
Authentication, role-based authorization and
company-level access control.

### Service Layer
Business logic, ownership checks, transactions,
stage transitions and interview scheduling.

### Repository Layer
Database queries using Spring Data JPA.

### Database Layer
PostgreSQL with versioned Flyway migrations.

## 5. Core Modules

- Authentication and authorization
- Company and membership management
- Job opening management
- Candidate management
- Application tracking
- Interview scheduling
- Feedback management
- Simulated communication
- Recruitment analytics

## 6. Security

- Password hashing
- Role-based access control
- Company-level data isolation
- Private resume metadata
- Environment-based credentials
- Input validation
- Safe error responses

## 7. Transaction Management

Stage changes and their audit events must be atomic.
Optimistic locking prevents stale application updates.
Database locking protects interview scheduling.
Repeated commands use documented retry keys.

## 8. External Integrations

All communications and invitations are simulated.
No real emails or employment offers are sent.

## 9. Testing

JUnit unit tests and PostgreSQL integration tests
will verify business rules, security and concurrency.

## 10. Design Decisions

Hiring decisions remain human-controlled.
The system does not automatically rank candidates.
