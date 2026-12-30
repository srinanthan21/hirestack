package com.hirestack.dto;

import com.hirestack.entity.ApplicationSource;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ApplicationRequest(

    @NotNull
    @Positive
    Long jobId,

    @NotNull
    @Positive
    Long candidateId,

    @Size(max = 5000)
    String notes,

    ApplicationSource source

) {}