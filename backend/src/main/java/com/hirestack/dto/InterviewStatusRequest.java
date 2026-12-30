package com.hirestack.dto;

import com.hirestack.entity.InterviewStatus;
import jakarta.validation.constraints.*;

public record InterviewStatusRequest(

    @NotNull
    InterviewStatus status

) {}