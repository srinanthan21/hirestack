package com.hirestack.controller;

import com.hirestack.dto.*;
import com.hirestack.service.InterviewFeedbackService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(
    "/api/companies/{companyId}/interviews/{interviewId}/feedback"
)
public class InterviewFeedbackController {

    private final InterviewFeedbackService feedbackService;

    public InterviewFeedbackController(
            InterviewFeedbackService feedbackService) {

        this.feedbackService = feedbackService;
    }

    // Create feedback draft
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InterviewFeedbackResponse createFeedback(
            @PathVariable Long companyId,
            @PathVariable Long interviewId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody InterviewFeedbackRequest request) {

        return feedbackService.createFeedback(
                companyId,
                interviewId,
                Long.valueOf(jwt.getSubject()),
                request
        );
    }

    // Update feedback draft
    @PutMapping
    public InterviewFeedbackResponse updateFeedback(
            @PathVariable Long companyId,
            @PathVariable Long interviewId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody InterviewFeedbackRequest request) {

        return feedbackService.updateFeedback(
                companyId,
                interviewId,
                Long.valueOf(jwt.getSubject()),
                request
        );
    }

    // Submit feedback
    @PostMapping("/submit")
    public InterviewFeedbackResponse submitFeedback(
            @PathVariable Long companyId,
            @PathVariable Long interviewId,
            @AuthenticationPrincipal Jwt jwt) {

        return feedbackService.submitFeedback(
                companyId,
                interviewId,
                Long.valueOf(jwt.getSubject())
        );
    }

    // Release feedback
    @PostMapping("/release")
    public InterviewFeedbackResponse releaseFeedback(
            @PathVariable Long companyId,
            @PathVariable Long interviewId,
            @AuthenticationPrincipal Jwt jwt) {

        return feedbackService.releaseFeedback(
                companyId,
                interviewId,
                Long.valueOf(jwt.getSubject())
        );
    }

    // View feedback
    @GetMapping
    public InterviewFeedbackResponse getFeedback(
            @PathVariable Long companyId,
            @PathVariable Long interviewId,
            @AuthenticationPrincipal Jwt jwt) {

        return feedbackService.getFeedback(
                companyId,
                interviewId,
                Long.valueOf(jwt.getSubject())
        );
    }

    // View feedback history
    @GetMapping("/history")
    public List<FeedbackHistoryResponse> getHistory(
            @PathVariable Long companyId,
            @PathVariable Long interviewId,
            @AuthenticationPrincipal Jwt jwt) {

        return feedbackService.getHistory(
                companyId,
                interviewId,
                Long.valueOf(jwt.getSubject())
        );
    }
}