package com.hirestack.service;

import com.hirestack.dto.ApplicationRequest;
import com.hirestack.dto.ApplicationResponse;
import com.hirestack.entity.*;
import com.hirestack.repository.*;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final CandidateRepository candidateRepository;
    private final UserRepository userRepository;
    private final AuthorizationService authorizationService;

    public ApplicationService(
            ApplicationRepository applicationRepository,
            JobRepository jobRepository,
            CandidateRepository candidateRepository,
            UserRepository userRepository,
            AuthorizationService authorizationService) {

        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
        this.candidateRepository = candidateRepository;
        this.userRepository = userRepository;
        this.authorizationService = authorizationService;
    }

    public ApplicationResponse createApplication(
            Long companyId,
            Long userId,
            ApplicationRequest request) {

        checkAccess(companyId, userId);

        Job job = jobRepository
            .findByIdAndCompanyId(
                request.jobId(), companyId
            )
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Job not found"
            ));

        if (!"OPEN".equals(job.getStatus().name())) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Job is not open"
            );
        }

        Candidate candidate = candidateRepository
            .findByIdAndCompanyId(
                request.candidateId(), companyId
            )
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Candidate not found"
            ));

        if (applicationRepository
                .existsByCompanyIdAndJobIdAndCandidateId(
                    companyId,
                    request.jobId(),
                    request.candidateId()
                )) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Candidate has already applied for this job"
            );
        }

        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "User not found"
            ));

        Application application = new Application();

        application.setCompany(job.getCompany());
        application.setJob(job);
        application.setCandidate(candidate);
        application.setStatus(ApplicationStatus.APPLIED);
        application.setNotes(request.notes());
        application.setCreatedBy(user);

        application.setSource(
            request.source() == null
                ? ApplicationSource.UNKNOWN
                : request.source()
        );

        try {

            Application saved =
                applicationRepository.saveAndFlush(application);

            return toResponse(saved);

        } catch (DataIntegrityViolationException e) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Application could not be created"
            );
        }
    }

    @Transactional(readOnly = true)
    public Page<ApplicationResponse> getApplications(
            Long companyId,
            Long userId,
            Pageable pageable) {

        checkAccess(companyId, userId);

        return applicationRepository
            .findByCompanyId(companyId, pageable)
            .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ApplicationResponse getApplication(
            Long companyId,
            Long userId,
            Long applicationId) {

        checkAccess(companyId, userId);

        Application application = applicationRepository
            .findByIdAndCompanyId(applicationId, companyId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Application not found"
            ));

        return toResponse(application);
    }

    @Transactional(readOnly = true)
    public Page<ApplicationResponse> getByJob(
            Long companyId,
            Long userId,
            Long jobId,
            Pageable pageable) {

        checkAccess(companyId, userId);

        return applicationRepository
            .findByCompanyIdAndJobId(
                companyId,
                jobId,
                pageable
            )
            .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<ApplicationResponse> getByCandidate(
            Long companyId,
            Long userId,
            Long candidateId,
            Pageable pageable) {

        checkAccess(companyId, userId);

        return applicationRepository
            .findByCompanyIdAndCandidateId(
                companyId,
                candidateId,
                pageable
            )
            .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<ApplicationResponse> getByStatus(
            Long companyId,
            Long userId,
            ApplicationStatus status,
            Pageable pageable) {

        checkAccess(companyId, userId);

        return applicationRepository
            .findByCompanyIdAndStatus(
                companyId,
                status,
                pageable
            )
            .map(this::toResponse);
    }

    private void checkAccess(
            Long companyId,
            Long userId) {

        authorizationService.requireRole(
            companyId,
            userId,
            Role.HR_ADMIN,
            Role.RECRUITER
        );
    }

    private ApplicationResponse toResponse(
            Application application) {

        return new ApplicationResponse(
            application.getId(),
            application.getCompany().getId(),
            application.getJob().getId(),
            application.getCandidate().getId(),
            application.getStatus(),
            application.getNotes(),
            application.getCreatedBy().getId(),
            application.getCreatedAt(),
            application.getUpdatedAt(),
            application.getSource()
        );
    }
}