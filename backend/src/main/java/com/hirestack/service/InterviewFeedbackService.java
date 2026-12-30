package com.hirestack.service;

import com.hirestack.dto.*;
import com.hirestack.entity.*;
import com.hirestack.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

@Service
public class InterviewFeedbackService {

    private final InterviewFeedbackRepository feedbackRepository;
    private final InterviewFeedbackHistoryRepository historyRepository;
    private final InterviewRepository interviewRepository;
    private final UserRepository userRepository;
    private final AuthorizationService authorizationService;
    private final ObjectMapper objectMapper;

    public InterviewFeedbackService(
            InterviewFeedbackRepository feedbackRepository,
            InterviewFeedbackHistoryRepository historyRepository,
            InterviewRepository interviewRepository,
            UserRepository userRepository,
            AuthorizationService authorizationService,
            ObjectMapper objectMapper) {

        this.feedbackRepository = feedbackRepository;
        this.historyRepository = historyRepository;
        this.interviewRepository = interviewRepository;
        this.userRepository = userRepository;
        this.authorizationService = authorizationService;
        this.objectMapper = objectMapper;
    }

    // Find interview within the company
    private Interview findInterview(
            Long companyId, Long interviewId) {

        return interviewRepository
                .findByIdAndCompanyId(interviewId, companyId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Interview not found"));
    }

    // Verify assigned interviewer
    private void verifyInterviewer(
            Long companyId, Long userId, Interview interview) {

        authorizationService.requireRole(
                companyId, userId, Role.INTERVIEWER);

        if (!Objects.equals(
                interview.getInterviewer().getId(), userId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not assigned to this interview");
        }
    }

    // Find existing feedback
    private InterviewFeedback findFeedback(Long interviewId) {

        return feedbackRepository
                .findByInterviewId(interviewId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Feedback not found"));
    }

    // Create feedback draft
    @Transactional
    public InterviewFeedbackResponse createFeedback(
            Long companyId,
            Long interviewId,
            Long userId,
            InterviewFeedbackRequest request) {

        Interview interview =
                findInterview(companyId, interviewId);

        verifyInterviewer(companyId, userId, interview);

        if (feedbackRepository.existsByInterviewId(interviewId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Feedback already exists");
        }

        InterviewFeedback feedback = new InterviewFeedback();

        feedback.setInterview(interview);
        feedback.setStatus(FeedbackStatus.DRAFT);
        feedback.setVersion(1);

        applyRequest(feedback, request);

        feedback = feedbackRepository.saveAndFlush(feedback);

        saveHistory(feedback, userId, "CREATED");

        return toResponse(feedback);
    }

    // Update feedback draft
    @Transactional
    public InterviewFeedbackResponse updateFeedback(
            Long companyId,
            Long interviewId,
            Long userId,
            InterviewFeedbackRequest request) {

        Interview interview =
                findInterview(companyId, interviewId);

        verifyInterviewer(companyId, userId, interview);

        InterviewFeedback feedback =
                findFeedback(interviewId);

        if (feedback.getStatus() != FeedbackStatus.DRAFT) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only draft feedback can be updated");
        }

        applyRequest(feedback, request);

        feedback.setVersion(feedback.getVersion() + 1);

        feedback = feedbackRepository.saveAndFlush(feedback);

        saveHistory(feedback, userId, "UPDATED");

        return toResponse(feedback);
    }

    // Submit feedback
    @Transactional
    public InterviewFeedbackResponse submitFeedback(
            Long companyId,
            Long interviewId,
            Long userId) {

        Interview interview =
                findInterview(companyId, interviewId);

        verifyInterviewer(companyId, userId, interview);

        InterviewFeedback feedback =
                findFeedback(interviewId);

        if (feedback.getStatus() != FeedbackStatus.DRAFT) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only draft feedback can be submitted");
        }

        if (!"COMPLETED".equals(
                interview.getStatus().name())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Interview must be completed before submission");
        }

        feedback.setStatus(FeedbackStatus.SUBMITTED);
        feedback.setVersion(feedback.getVersion() + 1);

        feedback = feedbackRepository.saveAndFlush(feedback);

        saveHistory(feedback, userId, "SUBMITTED");

        return toResponse(feedback);
    }

    // Release feedback - HR Admin only
    @Transactional
    public InterviewFeedbackResponse releaseFeedback(
            Long companyId,
            Long interviewId,
            Long userId) {

        authorizationService.requireRole(
                companyId, userId, Role.HR_ADMIN);

        findInterview(companyId, interviewId);

        InterviewFeedback feedback =
                findFeedback(interviewId);

        if (feedback.getStatus() != FeedbackStatus.SUBMITTED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only submitted feedback can be released");
        }

        feedback.setStatus(FeedbackStatus.RELEASED);
        feedback.setReleasedAt(Instant.now());
        feedback.setVersion(feedback.getVersion() + 1);

        feedback = feedbackRepository.saveAndFlush(feedback);

        saveHistory(feedback, userId, "RELEASED");

        return toResponse(feedback);
    }

    // View feedback
    @Transactional(readOnly = true)
    public InterviewFeedbackResponse getFeedback(
            Long companyId,
            Long interviewId,
            Long userId) {

        InterviewFeedback feedback =
                getReadableFeedback(
                        companyId, interviewId, userId);

        return toResponse(feedback);
    }

    // Verify feedback visibility
    private InterviewFeedback getReadableFeedback(
            Long companyId,
            Long interviewId,
            Long userId) {

        Interview interview =
                findInterview(companyId, interviewId);

        if (Objects.equals(
                interview.getInterviewer().getId(), userId)) {

            verifyInterviewer(companyId, userId, interview);

            return findFeedback(interviewId);
        }

        authorizationService.requireRole(
                companyId,
                userId,
                Role.HR_ADMIN,
                Role.RECRUITER);

        InterviewFeedback feedback =
                findFeedback(interviewId);

        if (feedback.getStatus() != FeedbackStatus.RELEASED) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Feedback has not been released");
        }

        return feedback;
    }

    // View revision history
    @Transactional(readOnly = true)
    public List<FeedbackHistoryResponse> getHistory(
            Long companyId,
            Long interviewId,
            Long userId) {

        InterviewFeedback feedback =
                getReadableFeedback(
                        companyId, interviewId, userId);

        // Only assigned interviewer or HR Admin
        if (!Objects.equals(
                feedback.getInterview()
                        .getInterviewer().getId(), userId)) {

            authorizationService.requireRole(
                    companyId, userId, Role.HR_ADMIN);
        }

        return historyRepository
                .findByFeedbackIdOrderByChangedAtDesc(
                        feedback.getId())
                .stream()
                .map(history -> new FeedbackHistoryResponse(
                        history.getId(),
                        history.getFeedback().getId(),
                        history.getVersion(),
                        history.getChangedBy().getId(),
                        history.getAction(),
                        history.getFeedbackSnapshot(),
                        history.getChangedAt()))
                .toList();
    }

    // Apply request values
    private void applyRequest(
            InterviewFeedback feedback,
            InterviewFeedbackRequest request) {

        feedback.setTechnicalRating(
                request.technicalRating());

        feedback.setCommunicationRating(
                request.communicationRating());

        feedback.setOverallRating(
                request.overallRating());

        feedback.setStrengths(request.strengths());
        feedback.setWeaknesses(request.weaknesses());
        feedback.setEvidence(request.evidence());
        feedback.setComments(request.comments());

        feedback.setRecommendation(
                request.recommendation());
    }

    // Save feedback revision history
    private void saveHistory(
            InterviewFeedback feedback,
            Long userId,
            String action) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));

        try {

            InterviewFeedbackHistory history =
                    new InterviewFeedbackHistory();

            history.setFeedback(feedback);
            history.setVersion(feedback.getVersion());
            history.setChangedBy(user);
            history.setAction(action);

            history.setFeedbackSnapshot(
                    objectMapper.writeValueAsString(
                            toResponse(feedback)));

            historyRepository.save(history);

        } catch (Exception exception) {

            throw new IllegalStateException(
                    "Failed to save feedback history",
                    exception);
        }
    }

    // Convert entity into response DTO
    private InterviewFeedbackResponse toResponse(
            InterviewFeedback feedback) {

        return new InterviewFeedbackResponse(
                feedback.getId(),
                feedback.getInterview().getId(),
                feedback.getTechnicalRating(),
                feedback.getCommunicationRating(),
                feedback.getOverallRating(),
                feedback.getStrengths(),
                feedback.getWeaknesses(),
                feedback.getEvidence(),
                feedback.getComments(),
                feedback.getRecommendation(),
                feedback.getStatus(),
                feedback.getVersion(),
                feedback.getCreatedAt(),
                feedback.getUpdatedAt(),
                feedback.getReleasedAt()
        );
    }
}