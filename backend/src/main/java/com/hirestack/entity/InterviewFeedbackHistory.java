package com.hirestack.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;

@Entity
@Table(name = "interview_feedback_history")
public class InterviewFeedbackHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "feedback_id", nullable = false)
    private InterviewFeedback feedback;

    @Column(nullable = false)
    private Integer version;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "changed_by", nullable = false)
    private User changedBy;

    @Column(nullable = false, length = 30)
    private String action;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "feedback_snapshot",
            nullable = false,
            columnDefinition = "jsonb")
    private String feedbackSnapshot;

    @Column(name = "changed_at", nullable = false)
    private Instant changedAt;

    @PrePersist
    public void onCreate() {
        changedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public InterviewFeedback getFeedback() {
        return feedback;
    }

    public void setFeedback(InterviewFeedback feedback) {
        this.feedback = feedback;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public User getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(User changedBy) {
        this.changedBy = changedBy;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getFeedbackSnapshot() {
        return feedbackSnapshot;
    }

    public void setFeedbackSnapshot(String feedbackSnapshot) {
        this.feedbackSnapshot = feedbackSnapshot;
    }

    public Instant getChangedAt() {
        return changedAt;
    }
}