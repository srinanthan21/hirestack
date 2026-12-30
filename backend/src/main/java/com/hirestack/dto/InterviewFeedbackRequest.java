package com.hirestack.dto;

import com.hirestack.entity.HiringRecommendation;
import jakarta.validation.constraints.*;

public record InterviewFeedbackRequest(

    @NotNull
    @Min(1)
    @Max(5)
    Integer technicalRating,

    @NotNull
    @Min(1)
    @Max(5)
    Integer communicationRating,

    @NotNull
    @Min(1)
    @Max(5)
    Integer overallRating,

    @NotBlank
    String strengths,

    String weaknesses,

    @NotBlank
    String evidence,

    String comments,

    @NotNull
    HiringRecommendation recommendation

) {}