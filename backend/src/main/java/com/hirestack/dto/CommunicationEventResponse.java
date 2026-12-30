package com.hirestack.dto;

import java.time.Instant;

public record CommunicationEventResponse(

    Long id,
    Long companyId,
    Long communicationId,
    String retryKey,
    String eventType,
    String eventMessage,
    Long performedBy,
    Instant createdAt

) {}