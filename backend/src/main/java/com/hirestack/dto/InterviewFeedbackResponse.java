package com.hirestack.dto;

import com.hirestack.entity.FeedbackStatus;
import com.hirestack.entity.HiringRecommendation;

import java.time.Instant;

public record InterviewFeedbackResponse(

    Long feedbackId,
    Long interviewId,

    Integer technicalRating,
    Integer communicationRating,
    Integer overallRating,

    String strengths,
    String weaknesses,
    String evidence,
    String comments,

    HiringRecommendation recommendation,
    FeedbackStatus status,

    Integer version,

    Instant createdAt,
    Instant updatedAt,
    Instant releasedAt

) {}