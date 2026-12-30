package com.hirestack.service;

import com.hirestack.dto.*;
import com.hirestack.entity.*;
import com.hirestack.repository.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class CommunicationService {

    private final CommunicationRepository repository;
    private final ApplicationRepository applicationRepository;
    private final AuthorizationService authorizationService;

    public CommunicationService(
            CommunicationRepository repository,
            ApplicationRepository applicationRepository,
            AuthorizationService authorizationService) {

        this.repository = repository;
        this.applicationRepository = applicationRepository;
        this.authorizationService = authorizationService;
    }

    private void authorize(Long companyId, Long userId) {

        authorizationService.requireRole(
            companyId, userId, Role.HR_ADMIN
        );
    }

    public CommunicationResponse create(
            Long companyId,
            Long userId,
            CommunicationRequest request) {

        authorize(companyId, userId);

        applicationRepository
            .findByIdAndCompanyId(
                request.applicationId(), companyId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Application not found"
            ));

        return repository.create(companyId, userId, request);
    }

    @Transactional(readOnly = true)
    public List<CommunicationResponse> getAll(
            Long companyId, Long userId, int page, int size) {

        authorize(companyId, userId);
        validatePage(page, size);

        return repository.findAll(
            companyId, size, (long) page * size
        );
    }

    @Transactional(readOnly = true)
    public CommunicationResponse getById(
            Long companyId, Long userId, Long id) {

        authorize(companyId, userId);

        return repository.findById(companyId, id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Communication not found"
            ));
    }

    public CommunicationEventResponse deliver(
            Long companyId,
            Long userId,
            Long id,
            CommunicationDeliveryRequest request) {

        authorize(companyId, userId);

        CommunicationResponse draft = repository
            .findForUpdate(companyId, id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Communication not found"
            ));

        String retryKey = request.retryKey().trim();

        var existing = repository.findByRetryKey(
            companyId, retryKey
        );

        if (existing.isPresent()) {
            return validateRetry(
                existing.get(), id, userId, request
            );
        }

        if (draft.status() == CommunicationStatus.DELIVERED) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Communication already delivered"
            );
        }

        var inserted = repository.createEvent(
            companyId,
            id,
            userId,
            retryKey,
            request.simulateFailure()
        );

        if (inserted.isEmpty()) {

            CommunicationEventResponse event =
                repository.findByRetryKey(companyId, retryKey)
                    .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Retry key conflict"
                    ));

            return validateRetry(event, id, userId, request);
        }

        if (!request.simulateFailure()) {
            repository.markDelivered(companyId, id);
        }

        return inserted.get();
    }

    private CommunicationEventResponse validateRetry(
            CommunicationEventResponse event,
            Long id,
            Long userId,
            CommunicationDeliveryRequest request) {

        String expectedType = request.simulateFailure()
            ? "SIMULATED_FAILURE"
            : "SIMULATED_DELIVERY";

        if (!event.communicationId().equals(id)
                || !event.performedBy().equals(userId)
                || !event.eventType().equals(expectedType)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Retry key already used for another request"
            );
        }

        return event;
    }

    @Transactional(readOnly = true)
    public List<CommunicationEventResponse> getHistory(
            Long companyId,
            Long userId,
            Long id,
            int page,
            int size) {

        getById(companyId, userId, id);
        validatePage(page, size);

        return repository.findHistory(
            companyId, id, size, (long) page * size
        );
    }

    private void validatePage(int page, int size) {

        if (page < 0 || size < 1 || size > 100) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid pagination parameters"
            );
        }
    }
}