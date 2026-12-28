package com.hirestack.controller;

import com.hirestack.dto.ApplicationRequest;
import com.hirestack.dto.ApplicationResponse;
import com.hirestack.entity.ApplicationStatus;
import com.hirestack.service.ApplicationService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/companies/{companyId}/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(
            ApplicationService applicationService) {

        this.applicationService = applicationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationResponse createApplication(
            @PathVariable Long companyId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ApplicationRequest request) {

        return applicationService.createApplication(
            companyId,
            Long.valueOf(jwt.getSubject()),
            request
        );
    }

    @GetMapping
    public Page<ApplicationResponse> getApplications(
            @PathVariable Long companyId,
            @AuthenticationPrincipal Jwt jwt,
            @PageableDefault(size = 20) Pageable pageable) {

        return applicationService.getApplications(
            companyId,
            Long.valueOf(jwt.getSubject()),
            pageable
        );
    }

    @GetMapping("/{applicationId}")
    public ApplicationResponse getApplication(
            @PathVariable Long companyId,
            @PathVariable Long applicationId,
            @AuthenticationPrincipal Jwt jwt) {

        return applicationService.getApplication(
            companyId,
            Long.valueOf(jwt.getSubject()),
            applicationId
        );
    }

    @GetMapping("/job/{jobId}")
    public Page<ApplicationResponse> getByJob(
            @PathVariable Long companyId,
            @PathVariable Long jobId,
            @AuthenticationPrincipal Jwt jwt,
            @PageableDefault(size = 20) Pageable pageable) {

        return applicationService.getByJob(
            companyId,
            Long.valueOf(jwt.getSubject()),
            jobId,
            pageable
        );
    }

    @GetMapping("/candidate/{candidateId}")
    public Page<ApplicationResponse> getByCandidate(
            @PathVariable Long companyId,
            @PathVariable Long candidateId,
            @AuthenticationPrincipal Jwt jwt,
            @PageableDefault(size = 20) Pageable pageable) {

        return applicationService.getByCandidate(
            companyId,
            Long.valueOf(jwt.getSubject()),
            candidateId,
            pageable
        );
    }

    @GetMapping("/status/{status}")
    public Page<ApplicationResponse> getByStatus(
            @PathVariable Long companyId,
            @PathVariable ApplicationStatus status,
            @AuthenticationPrincipal Jwt jwt,
            @PageableDefault(size = 20) Pageable pageable) {

        return applicationService.getByStatus(
            companyId,
            Long.valueOf(jwt.getSubject()),
            status,
            pageable
        );
    }
}