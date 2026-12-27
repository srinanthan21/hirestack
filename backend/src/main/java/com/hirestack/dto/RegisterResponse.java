package com.hirestack.dto;

public record RegisterResponse(

    Long userId,
    Long companyId,
    String fullName,
    String email,
    String role,
    String message

) {}