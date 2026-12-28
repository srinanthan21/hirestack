package com.hirestack.dto;

import com.hirestack.entity.EmploymentType;
import jakarta.validation.constraints.*;

public record JobRequest(

    @NotBlank
    @Size(max = 150)
    String title,

    @NotBlank
    @Size(max = 10000)
    String description,

    @NotBlank
    @Size(max = 150)
    String location,

    @NotNull
    EmploymentType employmentType

) {}