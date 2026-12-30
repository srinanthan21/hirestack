package com.hirestack.controller;

import com.hirestack.dto.*;
import com.hirestack.service.InterviewService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/companies/{companyId}/interviews")
public class InterviewController {

    private final InterviewService interviewService;

    public InterviewController(
            InterviewService interviewService) {

        this.interviewService = interviewService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InterviewResponse scheduleInterview(
            @PathVariable Long companyId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody InterviewRequest request) {

        return interviewService.scheduleInterview(
            companyId,
            Long.valueOf(jwt.getSubject()),
            request
        );
    }

    @GetMapping
    public Page<InterviewResponse> getInterviews(
            @PathVariable Long companyId,
            @AuthenticationPrincipal Jwt jwt,
            @PageableDefault(size = 20) Pageable pageable) {

        return interviewService.getInterviews(
            companyId,
            Long.valueOf(jwt.getSubject()),
            pageable
        );
    }

    @GetMapping("/my")
    public Page<InterviewResponse> getMyInterviews(
            @PathVariable Long companyId,
            @AuthenticationPrincipal Jwt jwt,
            @PageableDefault(size = 20) Pageable pageable) {

        return interviewService.getMyInterviews(
            companyId,
            Long.valueOf(jwt.getSubject()),
            pageable
        );
    }

    @PatchMapping("/{interviewId}/reschedule")
    public InterviewResponse rescheduleInterview(
            @PathVariable Long companyId,
            @PathVariable Long interviewId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody InterviewRescheduleRequest request) {

        return interviewService.rescheduleInterview(
            companyId,
            Long.valueOf(jwt.getSubject()),
            interviewId,
            request
        );
    }

    @PatchMapping("/{interviewId}/status")
    public InterviewResponse updateInterviewStatus(
            @PathVariable Long companyId,
            @PathVariable Long interviewId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody InterviewStatusRequest request) {

        return interviewService.updateInterviewStatus(
            companyId,
            Long.valueOf(jwt.getSubject()),
            interviewId,
            request
        );
    }
}