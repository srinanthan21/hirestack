package com.hirestack.dto;

import com.hirestack.entity.Role;
import jakarta.validation.constraints.*;

public record CreateEmployeeRequest(

    @NotBlank
    String fullName,

    @NotBlank
    @Email
    String email,

    @NotBlank
    @Size(min = 8, max = 72)
    String password,

    @NotNull
    Role role

) {}