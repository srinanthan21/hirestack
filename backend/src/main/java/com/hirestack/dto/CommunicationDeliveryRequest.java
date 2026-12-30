package com.hirestack.dto;

import jakarta.validation.constraints.*;

public record CommunicationDeliveryRequest(

    @NotBlank
    @Size(max = 100)
    String retryKey,

    boolean simulateFailure

) {}