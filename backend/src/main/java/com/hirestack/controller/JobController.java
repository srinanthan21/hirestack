package com.hirestack.controller;

import com.hirestack.dto.*;
import com.hirestack.service.JobService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/companies/{companyId}/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    // Create job
    @PostMapping
    public ResponseEntity<JobResponse> createJob(
            @PathVariable Long companyId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody JobRequest request) {

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(jobService.createJob(
                companyId,
                Long.valueOf(jwt.getSubject()),
                request
            ));
    }

    // View all jobs
    @GetMapping
    public List<JobResponse> getJobs(
            @PathVariable Long companyId,
            @AuthenticationPrincipal Jwt jwt) {

        return jobService.getJobs(
            companyId,
            Long.valueOf(jwt.getSubject())
        );
    }

    // View specific job
    @GetMapping("/{jobId}")
    public JobResponse getJob(
            @PathVariable Long companyId,
            @PathVariable Long jobId,
            @AuthenticationPrincipal Jwt jwt) {

        return jobService.getJob(
            companyId,
            Long.valueOf(jwt.getSubject()),
            jobId
        );
    }

    // Update job
    @PutMapping("/{jobId}")
    public JobResponse updateJob(
            @PathVariable Long companyId,
            @PathVariable Long jobId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody JobRequest request) {

        return jobService.updateJob(
            companyId,
            Long.valueOf(jwt.getSubject()),
            jobId,
            request
        );
    }

    // Open job
    @PatchMapping("/{jobId}/open")
    public JobResponse openJob(
            @PathVariable Long companyId,
            @PathVariable Long jobId,
            @AuthenticationPrincipal Jwt jwt) {

        return jobService.openJob(
            companyId,
            Long.valueOf(jwt.getSubject()),
            jobId
        );
    }

    // Close job
    @PatchMapping("/{jobId}/close")
    public JobResponse closeJob(
            @PathVariable Long companyId,
            @PathVariable Long jobId,
            @AuthenticationPrincipal Jwt jwt) {

        return jobService.closeJob(
            companyId,
            Long.valueOf(jwt.getSubject()),
            jobId
        );
    }
}