package com.hirestack.dto;

import java.time.Instant;

public record JobResponse(

    Long jobId,
    Long companyId,
    String title,
    String description,
    String location,
    String employmentType,
    String status,
    Long createdBy,
    Instant createdAt,
    Instant updatedAt

) {}