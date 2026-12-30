package com.hirestack.repository;

import com.hirestack.entity.InterviewFeedbackHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InterviewFeedbackHistoryRepository
        extends JpaRepository<InterviewFeedbackHistory, Long> {

    List<InterviewFeedbackHistory>
        findByFeedbackIdOrderByChangedAtDesc(Long feedbackId);
}