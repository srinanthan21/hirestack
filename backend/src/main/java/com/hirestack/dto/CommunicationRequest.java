package com.hirestack.dto;

import com.hirestack.entity.CommunicationType;
import jakarta.validation.constraints.*;

public record CommunicationRequest(

    @NotNull
    @Positive
    Long applicationId,

    @NotNull
    CommunicationType communicationType,

    @NotBlank
    @Size(max = 255)
    String subject,

    @NotBlank
    String message

) {}