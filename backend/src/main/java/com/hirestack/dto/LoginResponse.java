package com.hirestack.dto;

public record LoginResponse(

    Long userId,
    String fullName,
    String email,
    String token,
    String tokenType,
    String message

) {}