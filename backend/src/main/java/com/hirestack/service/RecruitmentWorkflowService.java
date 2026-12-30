package com.hirestack.service;

import com.hirestack.dto.*;
import com.hirestack.entity.*;
import com.hirestack.repository.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class RecruitmentWorkflowService {

    private final ApplicationRepository applicationRepository;

    private final ApplicationStatusHistoryRepository
        historyRepository;

    private final UserRepository userRepository;

    private final AuthorizationService authorizationService;

    public RecruitmentWorkflowService(
            ApplicationRepository applicationRepository,
            ApplicationStatusHistoryRepository historyRepository,
            UserRepository userRepository,
            AuthorizationService authorizationService) {

        this.applicationRepository = applicationRepository;
        this.historyRepository = historyRepository;
        this.userRepository = userRepository;
        this.authorizationService = authorizationService;
    }

    public ApplicationResponse updateStatus(
            Long companyId,
            Long userId,
            Long applicationId,
            UpdateApplicationStatusRequest request) {

        authorizationService.requireRole(
            companyId,
            userId,
            Role.HR_ADMIN,
            Role.RECRUITER
        );

        ApplicationStatus newStatus = request.status();

        if (newStatus == null) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Application status is required"
            );
        }

        if (newStatus == ApplicationStatus.OFFER ||
            newStatus == ApplicationStatus.HIRED ||
            newStatus == ApplicationStatus.REJECTED ||
            newStatus == ApplicationStatus.WITHDRAWN) {

            authorizationService.requireRole(
                companyId,
                userId,
                Role.HR_ADMIN
            );
        }

        Application application = applicationRepository
            .findForUpdate(applicationId, companyId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Application not found"
            ));

        ApplicationStatus oldStatus =
            application.getStatus();

        if (!isValidTransition(oldStatus, newStatus)) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid transition from " +
                oldStatus + " to " + newStatus
            );
        }

        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "User not found"
            ));

        application.setStatus(newStatus);

        ApplicationStatusHistory history =
            new ApplicationStatusHistory();

        history.setCompany(application.getCompany());
        history.setApplication(application);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setChangedBy(user);
        history.setRemarks(request.remarks());

        historyRepository.save(history);

        Application saved =
            applicationRepository.saveAndFlush(application);

        return toResponse(saved);
    }

    private boolean isValidTransition(
            ApplicationStatus current,
            ApplicationStatus next) {

        return switch (current) {

            case APPLIED ->
                next == ApplicationStatus.SCREENING ||
                next == ApplicationStatus.REJECTED ||
                next == ApplicationStatus.WITHDRAWN;

            case SCREENING ->
                next == ApplicationStatus.SHORTLISTED ||
                next == ApplicationStatus.REJECTED ||
                next == ApplicationStatus.WITHDRAWN;

            case SHORTLISTED ->
                next == ApplicationStatus.INTERVIEW ||
                next == ApplicationStatus.REJECTED ||
                next == ApplicationStatus.WITHDRAWN;

            case INTERVIEW ->
                next == ApplicationStatus.OFFER ||
                next == ApplicationStatus.REJECTED ||
                next == ApplicationStatus.WITHDRAWN;

            case OFFER ->
                next == ApplicationStatus.HIRED ||
                next == ApplicationStatus.REJECTED ||
                next == ApplicationStatus.WITHDRAWN;

            case HIRED, REJECTED, WITHDRAWN -> false;
        };
    }

    @Transactional(readOnly = true)
    public Page<ApplicationStatusHistoryResponse> getHistory(
            Long companyId,
            Long userId,
            Long applicationId,
            Pageable pageable) {

        authorizationService.requireRole(
            companyId,
            userId,
            Role.HR_ADMIN,
            Role.RECRUITER
        );

        applicationRepository
            .findByIdAndCompanyId(
                applicationId,
                companyId
            )
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Application not found"
            ));

        return historyRepository
            .findByCompanyIdAndApplicationIdOrderByChangedAtDesc(
                companyId,
                applicationId,
                pageable
            )
            .map(history -> new ApplicationStatusHistoryResponse(
                history.getId(),
                history.getCompany().getId(),
                history.getApplication().getId(),
                history.getOldStatus(),
                history.getNewStatus(),
                history.getChangedBy().getId(),
                history.getRemarks(),
                history.getChangedAt()
            ));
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