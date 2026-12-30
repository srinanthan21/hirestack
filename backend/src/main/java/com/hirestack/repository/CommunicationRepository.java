package com.hirestack.repository;

import com.hirestack.dto.*;
import com.hirestack.entity.*;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
public class CommunicationRepository {

    private final JdbcTemplate jdbc;

    public CommunicationRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<CommunicationResponse> draftMapper =
        (rs, rowNum) -> {

            Timestamp delivered = rs.getTimestamp("delivered_at");

            return new CommunicationResponse(
                rs.getLong("id"),
                rs.getLong("company_id"),
                rs.getLong("application_id"),
                CommunicationType.valueOf(
                    rs.getString("communication_type")),
                rs.getString("subject"),
                rs.getString("message"),
                CommunicationStatus.valueOf(
                    rs.getString("status")),
                rs.getLong("created_by"),
                rs.getTimestamp("created_at").toInstant(),
                delivered == null ? null : delivered.toInstant()
            );
        };

    private final RowMapper<CommunicationEventResponse> eventMapper =
        (rs, rowNum) -> new CommunicationEventResponse(
            rs.getLong("id"),
            rs.getLong("company_id"),
            rs.getLong("communication_id"),
            rs.getString("retry_key"),
            rs.getString("event_type"),
            rs.getString("event_message"),
            rs.getLong("performed_by"),
            rs.getTimestamp("created_at").toInstant()
        );

    public CommunicationResponse create(
            Long companyId,
            Long userId,
            CommunicationRequest request) {

        return jdbc.queryForObject("""
            INSERT INTO communication_drafts
            (company_id, application_id, communication_type,
             subject, message, created_by)
            VALUES (?, ?, ?, ?, ?, ?)
            RETURNING *
            """,
            draftMapper,
            companyId,
            request.applicationId(),
            request.communicationType().name(),
            request.subject(),
            request.message(),
            userId
        );
    }

    public Optional<CommunicationResponse> findById(
            Long companyId, Long id) {

        return jdbc.query("""
            SELECT * FROM communication_drafts
            WHERE company_id = ? AND id = ?
            """, draftMapper, companyId, id)
            .stream().findFirst();
    }

    public Optional<CommunicationResponse> findForUpdate(
            Long companyId, Long id) {

        return jdbc.query("""
            SELECT * FROM communication_drafts
            WHERE company_id = ? AND id = ?
            FOR UPDATE
            """, draftMapper, companyId, id)
            .stream().findFirst();
    }

    public List<CommunicationResponse> findAll(
            Long companyId, int limit, long offset) {

        return jdbc.query("""
            SELECT * FROM communication_drafts
            WHERE company_id = ?
            ORDER BY id DESC
            LIMIT ? OFFSET ?
            """, draftMapper, companyId, limit, offset);
    }

    public Optional<CommunicationEventResponse> findByRetryKey(
            Long companyId, String retryKey) {

        return jdbc.query("""
            SELECT * FROM communication_events
            WHERE company_id = ? AND retry_key = ?
            """, eventMapper, companyId, retryKey)
            .stream().findFirst();
    }

    public Optional<CommunicationEventResponse> createEvent(
            Long companyId,
            Long communicationId,
            Long userId,
            String retryKey,
            boolean failure) {

        return jdbc.query("""
            INSERT INTO communication_events
            (company_id, communication_id, retry_key,
             event_type, event_message, performed_by)
            VALUES (?, ?, ?, ?, ?, ?)
            ON CONFLICT (company_id, retry_key) DO NOTHING
            RETURNING *
            """,
            eventMapper,
            companyId,
            communicationId,
            retryKey,
            failure ? "SIMULATED_FAILURE" : "SIMULATED_DELIVERY",
            failure ? "Simulated delivery failed"
                    : "Simulated delivery successful",
            userId
        ).stream().findFirst();
    }

    public void markDelivered(Long companyId, Long id) {

        jdbc.update("""
            UPDATE communication_drafts
            SET status = 'DELIVERED',
                delivered_at = NOW()
            WHERE company_id = ? AND id = ?
            """, companyId, id);
    }

    public List<CommunicationEventResponse> findHistory(
            Long companyId, Long id, int limit, long offset) {

        return jdbc.query("""
            SELECT * FROM communication_events
            WHERE company_id = ?
            AND communication_id = ?
            ORDER BY id DESC
            LIMIT ? OFFSET ?
            """, eventMapper, companyId, id, limit, offset);
    }
}