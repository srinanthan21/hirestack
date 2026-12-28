package com.hirestack.dto;

import jakarta.validation.constraints.*;

public record CandidateRequest(

    @NotBlank
    @Size(max = 150)
    String fullName,

    @NotBlank
    @Email
    @Size(max = 150)
    String email,

    @Size(max = 20)
    String phone,

    @Size(max = 150)
    String location,

    @Size(max = 5000)
    String skills,

    @NotNull
    @Min(0)
    Integer experienceYears,

    @Size(max = 255)
    String resumeFileName

) {}