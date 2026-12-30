package com.hirestack.dto;

import com.hirestack.entity.InterviewType;
import jakarta.validation.constraints.*;
import java.time.Instant;

public record InterviewRequest(

    @NotNull
    @Positive
    Long applicationId,

    @NotNull
    @Positive
    Long interviewerId,

    @NotNull
    InterviewType interviewType,

    @NotNull
    @Future
    Instant scheduledAt,

    @NotNull
    @Min(15)
    @Max(480)
    Integer durationMinutes,

    @Size(max = 1000)
    String meetingLink,

    @Size(max = 255)
    String location,

    @Size(max = 5000)
    String notes

) {}