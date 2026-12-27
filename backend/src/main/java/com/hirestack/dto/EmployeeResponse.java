package com.hirestack.dto;

public record EmployeeResponse(

    Long userId,
    Long companyId,
    String fullName,
    String email,
    String role

) {}