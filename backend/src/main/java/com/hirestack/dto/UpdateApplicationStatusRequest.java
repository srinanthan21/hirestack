package com.hirestack.dto;

import com.hirestack.entity.ApplicationStatus;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateApplicationStatusRequest(

    @NotNull
    ApplicationStatus status,

    @Size(max = 5000)
    String remarks

) {}