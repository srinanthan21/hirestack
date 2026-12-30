package com.hirestack.dto;

import java.time.Instant;

public record FeedbackHistoryResponse(

    Long historyId,
    Long feedbackId,
    Integer version,
    Long changedBy,
    String action,
    String feedbackSnapshot,
    Instant changedAt

) {}