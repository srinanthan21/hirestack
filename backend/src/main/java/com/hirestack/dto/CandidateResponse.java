package com.hirestack.dto;

import java.time.Instant;

public record CandidateResponse(

    Long candidateId,
    Long companyId,
    String fullName,
    String email,
    String phone,
    String location,
    String skills,
    Integer experienceYears,
    String resumeFileName,
    Long createdBy,
    Instant createdAt,
    Instant updatedAt

) {}