package com.hirestack.dto;

import java.time.Instant;
import com.hirestack.entity.CommunicationType;
import com.hirestack.entity.CommunicationStatus;

public record CommunicationResponse(

    Long id,
    Long companyId,
    Long applicationId,
    CommunicationType communicationType,
    String subject,
    String message,
    CommunicationStatus status,
    Long createdBy,
    Instant createdAt,
    Instant deliveredAt

) {}