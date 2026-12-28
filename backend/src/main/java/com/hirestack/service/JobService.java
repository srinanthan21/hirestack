package com.hirestack.service;

import com.hirestack.dto.*;
import com.hirestack.entity.*;
import com.hirestack.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final AuthorizationService authorizationService;

    public JobService(
            JobRepository jobRepository,
            CompanyRepository companyRepository,
            UserRepository userRepository,
            AuthorizationService authorizationService) {

        this.jobRepository = jobRepository;
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
        this.authorizationService = authorizationService;
    }

    // Check permissions
    private void checkPermission(
            Long companyId, Long userId) {

        authorizationService.requireRole(
            companyId,
            userId,
            Role.HR_ADMIN,
            Role.RECRUITER
        );
    }

    // Create job
    @Transactional
    public JobResponse createJob(
            Long companyId,
            Long userId,
            JobRequest request) {

        checkPermission(companyId, userId);

        Company company = companyRepository
            .findById(companyId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Company not found"
            ));

        User user = userRepository
            .findById(userId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "User not found"
            ));

        Job job = new Job();

        job.setCompany(company);
        job.setCreatedBy(user);
        job.setStatus(JobStatus.DRAFT);

        updateDetails(job, request);

        return toResponse(jobRepository.saveAndFlush(job));
    }

    // View all jobs
    @Transactional(readOnly = true)
    public List<JobResponse> getJobs(
            Long companyId, Long userId) {

        checkPermission(companyId, userId);

        return jobRepository.findByCompanyId(companyId)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    // View a single job
    @Transactional(readOnly = true)
    public JobResponse getJob(
            Long companyId,
            Long userId,
            Long jobId) {

        checkPermission(companyId, userId);

        return toResponse(findJob(companyId, jobId));
    }

    // Update job details
    @Transactional
    public JobResponse updateJob(
            Long companyId,
            Long userId,
            Long jobId,
            JobRequest request) {

        checkPermission(companyId, userId);

        Job job = findJob(companyId, jobId);

        if (job.getStatus() == JobStatus.CLOSED) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Closed jobs cannot be updated"
            );
        }

        updateDetails(job, request);

        return toResponse(jobRepository.saveAndFlush(job));
    }

    // Open a job
    @Transactional
    public JobResponse openJob(
            Long companyId,
            Long userId,
            Long jobId) {

        checkPermission(companyId, userId);

        Job job = findJob(companyId, jobId);

        if (job.getStatus() != JobStatus.DRAFT) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Only draft jobs can be opened"
            );
        }

        job.setStatus(JobStatus.OPEN);

        return toResponse(jobRepository.saveAndFlush(job));
    }

    // Close a job
    @Transactional
    public JobResponse closeJob(
            Long companyId,
            Long userId,
            Long jobId) {

        checkPermission(companyId, userId);

        Job job = findJob(companyId, jobId);

        if (job.getStatus() != JobStatus.OPEN) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Only open jobs can be closed"
            );
        }

        job.setStatus(JobStatus.CLOSED);

        return toResponse(jobRepository.saveAndFlush(job));
    }

    // Find job within the company
    private Job findJob(Long companyId, Long jobId) {

        return jobRepository
            .findByIdAndCompanyId(jobId, companyId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Job not found"
            ));
    }

    // Update job fields
    private void updateDetails(
            Job job, JobRequest request) {

        job.setTitle(request.title().trim());
        job.setDescription(request.description().trim());
        job.setLocation(request.location().trim());
        job.setEmploymentType(request.employmentType());
    }

    // Convert entity into response DTO
    private JobResponse toResponse(Job job) {

        return new JobResponse(
            job.getId(),
            job.getCompany().getId(),
            job.getTitle(),
            job.getDescription(),
            job.getLocation(),
            job.getEmploymentType().name(),
            job.getStatus().name(),
            job.getCreatedBy().getId(),
            job.getCreatedAt(),
            job.getUpdatedAt()
        );
    }
}