package com.hirestack.dto;

import com.hirestack.entity.InterviewType;
import com.hirestack.entity.InterviewStatus;
import java.time.Instant;

public record InterviewResponse(

    Long interviewId,
    Long companyId,
    Long applicationId,
    Long interviewerId,
    InterviewType interviewType,
    Instant scheduledAt,
    Integer durationMinutes,
    String meetingLink,
    String location,
    InterviewStatus status,
    String notes,
    Long createdBy,
    Instant createdAt,
    Instant updatedAt

) {}