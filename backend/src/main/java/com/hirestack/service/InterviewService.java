package com.hirestack.service;

import com.hirestack.dto.*;
import com.hirestack.entity.*;
import com.hirestack.repository.*;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;

@Service
@Transactional
public class InterviewService {

    private final InterviewRepository interviewRepository;
    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final AuthorizationService authorizationService;
    private final EntityManager entityManager;

    public InterviewService(
            InterviewRepository interviewRepository,
            ApplicationRepository applicationRepository,
            UserRepository userRepository,
            AuthorizationService authorizationService,
            EntityManager entityManager) {

        this.interviewRepository = interviewRepository;
        this.applicationRepository = applicationRepository;
        this.userRepository = userRepository;
        this.authorizationService = authorizationService;
        this.entityManager = entityManager;
    }

    public InterviewResponse scheduleInterview(
            Long companyId,
            Long userId,
            InterviewRequest request) {

        authorizationService.requireRole(
            companyId,
            userId,
            Role.HR_ADMIN,
            Role.RECRUITER
        );

        Application application = applicationRepository
            .findForUpdate(
                request.applicationId(), companyId
            )
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Application not found"
            ));

        if (application.getStatus() !=
                ApplicationStatus.SHORTLISTED &&
            application.getStatus() !=
                ApplicationStatus.INTERVIEW) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Candidate is not shortlisted"
            );
        }

        User interviewer = entityManager.find(
            User.class,
            request.interviewerId(),
            LockModeType.PESSIMISTIC_WRITE
        );

        if (interviewer == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Interviewer not found"
            );
        }

        authorizationService.requireRole(
            companyId,
            request.interviewerId(),
            Role.INTERVIEWER
        );

        User creator = userRepository.findById(userId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "User not found"
            ));

        validateDetails(request);

        checkConflict(
            companyId,
            request.interviewerId(),
            request.scheduledAt(),
            request.durationMinutes()
        );

        Interview interview = new Interview();

        interview.setCompany(application.getCompany());
        interview.setApplication(application);
        interview.setInterviewer(interviewer);
        interview.setInterviewType(request.interviewType());
        interview.setScheduledAt(request.scheduledAt());
        interview.setDurationMinutes(
            request.durationMinutes()
        );
        interview.setMeetingLink(request.meetingLink());
        interview.setLocation(request.location());
        interview.setNotes(request.notes());
        interview.setStatus(InterviewStatus.SCHEDULED);
        interview.setCreatedBy(creator);

        return toResponse(
            interviewRepository.saveAndFlush(interview)
        );
    }

    private void validateDetails(
            InterviewRequest request) {

        if (!request.scheduledAt().isAfter(Instant.now())) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Interview must be scheduled in the future"
            );
        }

        if (request.interviewType() == InterviewType.ONLINE
                && (request.meetingLink() == null ||
                    request.meetingLink().isBlank())) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Meeting link is required"
            );
        }

        if (request.interviewType() == InterviewType.IN_PERSON
                && (request.location() == null ||
                    request.location().isBlank())) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Interview location is required"
            );
        }
    }

    private void checkConflict(
            Long companyId,
            Long interviewerId,
            Instant start,
            Integer duration) {

        Instant end = start.plusSeconds(duration * 60L);

        var interviews = interviewRepository
            .findByCompanyIdAndInterviewerIdAndStatus(
                companyId,
                interviewerId,
                InterviewStatus.SCHEDULED
            );

        for (Interview existing : interviews) {

            Instant existingStart =
                existing.getScheduledAt();

            Instant existingEnd =
                existingStart.plusSeconds(
                    existing.getDurationMinutes() * 60L
                );

            if (start.isBefore(existingEnd) &&
                end.isAfter(existingStart)) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Interviewer already has an interview"
                );
            }
        }
    }

    @Transactional(readOnly = true)
    public Page<InterviewResponse> getInterviews(
            Long companyId,
            Long userId,
            Pageable pageable) {

        authorizationService.requireRole(
            companyId,
            userId,
            Role.HR_ADMIN,
            Role.RECRUITER
        );

        return interviewRepository
            .findByCompanyId(companyId, pageable)
            .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<InterviewResponse> getMyInterviews(
            Long companyId,
            Long userId,
            Pageable pageable) {

        authorizationService.requireRole(
            companyId,
            userId,
            Role.INTERVIEWER
        );

        return interviewRepository
            .findByCompanyIdAndInterviewerId(
                companyId, userId, pageable
            )
            .map(this::toResponse);
    }

    private InterviewResponse toResponse(
            Interview interview) {

        return new InterviewResponse(
            interview.getId(),
            interview.getCompany().getId(),
            interview.getApplication().getId(),
            interview.getInterviewer().getId(),
            interview.getInterviewType(),
            interview.getScheduledAt(),
            interview.getDurationMinutes(),
            interview.getMeetingLink(),
            interview.getLocation(),
            interview.getStatus(),
            interview.getNotes(),
            interview.getCreatedBy().getId(),
            interview.getCreatedAt(),
            interview.getUpdatedAt()
        );
    }

    public InterviewResponse rescheduleInterview(
            Long companyId,
            Long userId,
            Long interviewId,
            InterviewRescheduleRequest request) {

        authorizationService.requireRole(
            companyId, userId,
            Role.HR_ADMIN, Role.RECRUITER
        );

        Interview interview = interviewRepository
            .findByIdAndCompanyId(interviewId, companyId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Interview not found"
            ));

        Long interviewerId = interview.getInterviewer().getId();

        entityManager.find(
            User.class,
            interviewerId,
            LockModeType.PESSIMISTIC_WRITE
        );

        entityManager.refresh(
            interview,
            LockModeType.PESSIMISTIC_WRITE
        );

        if (interview.getStatus() != InterviewStatus.SCHEDULED) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Only scheduled interviews can be rescheduled"
            );
        }

        Instant start = request.scheduledAt();

        Instant end = start.plusSeconds(
            request.durationMinutes() * 60L
        );

        if (!start.isAfter(Instant.now())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Interview must be in the future"
            );
        }

        var interviews = interviewRepository
            .findByCompanyIdAndInterviewerIdAndStatus(
                companyId,
                interviewerId,
                InterviewStatus.SCHEDULED
            );

        for (Interview existing : interviews) {

            if (existing.getId().equals(interviewId)) {
                continue;
            }

            Instant existingStart = existing.getScheduledAt();

            Instant existingEnd = existingStart.plusSeconds(
                existing.getDurationMinutes() * 60L
            );

            if (start.isBefore(existingEnd)
                    && end.isAfter(existingStart)) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Interviewer already has an interview"
                );
            }
        }

        interview.setScheduledAt(start);
        interview.setDurationMinutes(
            request.durationMinutes()
        );

        return toResponse(
            interviewRepository.saveAndFlush(interview)
        );
    }

    public InterviewResponse updateInterviewStatus(
            Long companyId, Long userId, Long interviewId,
            InterviewStatusRequest request) {

        authorizationService.requireRole(companyId, userId,
            Role.HR_ADMIN, Role.RECRUITER, Role.INTERVIEWER);

        Interview interview = interviewRepository
            .findByIdAndCompanyId(interviewId, companyId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Interview not found"));

        if (request.status() == InterviewStatus.CANCELLED) {
            authorizationService.requireRole(companyId, userId,
                Role.HR_ADMIN, Role.RECRUITER);
        } else if (request.status() == InterviewStatus.COMPLETED) {
            if (!interview.getInterviewer().getId().equals(userId)) {
                authorizationService.requireRole(companyId, userId,
                    Role.HR_ADMIN, Role.RECRUITER);
            }
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Invalid status transition");
        }

        entityManager.find(User.class, interview.getInterviewer().getId(),
            LockModeType.PESSIMISTIC_WRITE);
        entityManager.refresh(interview, LockModeType.PESSIMISTIC_WRITE);

        if (interview.getStatus() != InterviewStatus.SCHEDULED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Interview is already completed or cancelled");
        }

        interview.setStatus(request.status());
        return toResponse(interviewRepository.saveAndFlush(interview));
    }
}
