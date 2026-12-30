package com.hirestack.dto;

import com.hirestack.entity.ApplicationStatus;
import com.hirestack.entity.ApplicationSource;

import java.time.Instant;

public record ApplicationResponse(

    Long applicationId,
    Long companyId,
    Long jobId,
    Long candidateId,
    ApplicationStatus status,
    String notes,
    Long createdBy,
    Instant createdAt,
    Instant updatedAt,
    ApplicationSource source

) {}