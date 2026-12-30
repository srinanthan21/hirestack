package com.hirestack.service;

import com.hirestack.entity.Role;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

@Service
@Transactional(readOnly = true)
public class AnalyticsService {

    private final JdbcTemplate jdbc;
    private final AuthorizationService authorizationService;

    public AnalyticsService(
            JdbcTemplate jdbc,
            AuthorizationService authorizationService) {

        this.jdbc = jdbc;
        this.authorizationService = authorizationService;
    }

    private void authorize(Long companyId, Long userId) {

        authorizationService.requireRole(
            companyId, userId, Role.HR_ADMIN
        );
    }

    // Dashboard Statistics
    public Map<String, Object> getDashboard(
            Long companyId, Long userId) {

        authorize(companyId, userId);

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("totalJobs", jdbc.queryForObject("""
            SELECT COUNT(*) FROM jobs
            WHERE company_id = ?
            """, Long.class, companyId));

        result.put("totalCandidates", jdbc.queryForObject("""
            SELECT COUNT(*) FROM candidates
            WHERE company_id = ?
            """, Long.class, companyId));

        result.put("totalApplications", jdbc.queryForObject("""
            SELECT COUNT(*) FROM applications
            WHERE company_id = ?
            """, Long.class, companyId));

        result.put("totalInterviews", jdbc.queryForObject("""
            SELECT COUNT(*) FROM interviews
            WHERE company_id = ?
            """, Long.class, companyId));

        result.put("hiredCandidates", jdbc.queryForObject("""
            SELECT COUNT(DISTINCT candidate_id)
            FROM applications
            WHERE company_id = ?
            AND status = 'HIRED'
            """, Long.class, companyId));

        result.put("rejectedApplications", jdbc.queryForObject("""
            SELECT COUNT(*) FROM applications
            WHERE company_id = ?
            AND status = 'REJECTED'
            """, Long.class, companyId));

        result.put("deliveredCommunications", jdbc.queryForObject("""
            SELECT COUNT(*) FROM communication_drafts
            WHERE company_id = ?
            AND status = 'DELIVERED'
            """, Long.class, companyId));

        return result;
    }

    // Current Recruitment Pipeline
    public List<Map<String, Object>> getPipeline(
            Long companyId, Long userId) {

        authorize(companyId, userId);

        return jdbc.queryForList("""
            SELECT status AS stage,
                   COUNT(*) AS total
            FROM applications
            WHERE company_id = ?
            GROUP BY status
            ORDER BY status
            """, companyId);
    }

    // Historical Recruitment Funnel
    public List<Map<String, Object>> getFunnel(
            Long companyId, Long userId) {

        authorize(companyId, userId);

        return jdbc.queryForList("""
            WITH stage_visits AS (
                SELECT id AS application_id,
                       'APPLIED' AS stage
                FROM applications
                WHERE company_id = ?

                UNION

                SELECT application_id, new_status AS stage
                FROM application_status_history
                WHERE company_id = ?
            )
            SELECT stage,
                   COUNT(DISTINCT application_id) AS total
            FROM stage_visits
            GROUP BY stage
            ORDER BY stage
            """, companyId, companyId);
    }

    // Average Time to Hire
    public Map<String, Object> getTimeToHire(
            Long companyId, Long userId) {

        authorize(companyId, userId);

        return jdbc.queryForMap("""
            WITH hired AS (
                SELECT application_id,
                       MIN(changed_at) AS hired_at
                FROM application_status_history
                WHERE company_id = ?
                AND new_status = 'HIRED'
                GROUP BY application_id
            )
            SELECT COUNT(*) AS hired_applications,
                   ROUND(AVG(
                       EXTRACT(EPOCH FROM
                       (h.hired_at - a.created_at))
                       / 86400
                   ), 2) AS average_days_to_hire
            FROM applications a
            JOIN hired h ON h.application_id = a.id
            WHERE a.company_id = ?
            AND a.status = 'HIRED'
            """, companyId, companyId);
    }

    // Pending Recruitment Activities
    public Map<String, Object> getPendingActivities(
            Long companyId, Long userId) {

        authorize(companyId, userId);

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("scheduledInterviews", jdbc.queryForObject("""
            SELECT COUNT(*) FROM interviews
            WHERE company_id = ?
            AND status = 'SCHEDULED'
            """, Long.class, companyId));

        result.put("pendingFeedback", jdbc.queryForObject("""
            SELECT COUNT(*)
            FROM interviews i
            LEFT JOIN interview_feedback f
                ON f.interview_id = i.id
            WHERE i.company_id = ?
            AND i.status = 'COMPLETED'
            AND (f.id IS NULL OR f.status = 'DRAFT')
            """, Long.class, companyId));

        result.put("pendingFeedbackRelease", jdbc.queryForObject("""
            SELECT COUNT(*)
            FROM interview_feedback f
            JOIN interviews i ON i.id = f.interview_id
            WHERE i.company_id = ?
            AND f.status = 'SUBMITTED'
            """, Long.class, companyId));

        result.put("pendingCommunications", jdbc.queryForObject("""
            SELECT COUNT(*) FROM communication_drafts
            WHERE company_id = ?
            AND status = 'DRAFT'
            """, Long.class, companyId));

        return result;
    }

    // Recruitment Source Analytics
    public List<Map<String, Object>> getSourceAnalytics(
            Long companyId, Long userId) {

        authorize(companyId, userId);

        return jdbc.queryForList("""
            SELECT source,

                   COUNT(*) AS total_applications,

                   COUNT(DISTINCT candidate_id)
                       AS total_candidates,

                   COUNT(*) FILTER (
                       WHERE status = 'HIRED'
                   ) AS hired_applications,

                   COUNT(*) FILTER (
                       WHERE status = 'REJECTED'
                   ) AS rejected_applications,

                   ROUND(
                       100.0 * COUNT(*) FILTER (
                           WHERE status = 'HIRED'
                       ) / COUNT(*), 2
                   ) AS hire_rate_percentage

            FROM applications
            WHERE company_id = ?
            GROUP BY source
            ORDER BY source
            """, companyId);
    }
}