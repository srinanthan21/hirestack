package com.hirestack.dto;

import jakarta.validation.constraints.*;
import java.time.Instant;

public record InterviewRescheduleRequest(

    @NotNull
    @Future
    Instant scheduledAt,

    @NotNull
    @Min(15)
    @Max(480)
    Integer durationMinutes

) {}