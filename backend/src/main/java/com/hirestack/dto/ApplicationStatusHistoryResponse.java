package com.hirestack.dto;

import com.hirestack.entity.ApplicationStatus;
import java.time.Instant;

public record ApplicationStatusHistoryResponse(

    Long historyId,
    Long companyId,
    Long applicationId,
    ApplicationStatus oldStatus,
    ApplicationStatus newStatus,
    Long changedBy,
    String remarks,
    Instant changedAt

) {}