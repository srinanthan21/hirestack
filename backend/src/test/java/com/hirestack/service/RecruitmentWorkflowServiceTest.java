package com.hirestack.service;

import com.hirestack.dto.UpdateApplicationStatusRequest;
import com.hirestack.entity.*;
import com.hirestack.repository.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RecruitmentWorkflowServiceTest {

    private ApplicationRepository applicationRepository;

    private ApplicationStatusHistoryRepository historyRepository;

    private UserRepository userRepository;

    private AuthorizationService authorizationService;

    private RecruitmentWorkflowService service;

    @BeforeEach
    void setUp() {

        applicationRepository =
            mock(ApplicationRepository.class);

        historyRepository =
            mock(ApplicationStatusHistoryRepository.class);

        userRepository =
            mock(UserRepository.class);

        authorizationService =
            mock(AuthorizationService.class);

        service = new RecruitmentWorkflowService(
            applicationRepository,
            historyRepository,
            userRepository,
            authorizationService
        );
    }

    private void checkInvalidTransition(
            ApplicationStatus current,
            ApplicationStatus next) {

        Application application = new Application();
        application.setStatus(current);

        when(applicationRepository.findForUpdate(1L, 1L))
            .thenReturn(Optional.of(application));

        UpdateApplicationStatusRequest request =
            mock(UpdateApplicationStatusRequest.class);

        when(request.status()).thenReturn(next);

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> service.updateStatus(
                1L, 1L, 1L, request
            )
        );

        assertEquals(
            HttpStatus.BAD_REQUEST,
            exception.getStatusCode()
        );

        assertEquals(current, application.getStatus());

        verifyNoInteractions(historyRepository);
    }

    @Test
    void cannotSkipDirectlyToOffer() {

        checkInvalidTransition(
            ApplicationStatus.SHORTLISTED,
            ApplicationStatus.OFFER
        );
    }

    @Test
    void cannotHireBeforeOffer() {

        checkInvalidTransition(
            ApplicationStatus.INTERVIEW,
            ApplicationStatus.HIRED
        );
    }

    @Test
    void hiredApplicationCannotBeReopened() {

        checkInvalidTransition(
            ApplicationStatus.HIRED,
            ApplicationStatus.SCREENING
        );
    }

    @Test
    void rejectedApplicationCannotBeReopened() {

        checkInvalidTransition(
            ApplicationStatus.REJECTED,
            ApplicationStatus.APPLIED
        );
    }

    @Test
    void withdrawnApplicationCannotBeReopened() {

        checkInvalidTransition(
            ApplicationStatus.WITHDRAWN,
            ApplicationStatus.APPLIED
        );
    }

    @Test
    void applicationNotFound() {

        when(applicationRepository.findForUpdate(1L, 1L))
            .thenReturn(Optional.empty());

        UpdateApplicationStatusRequest request =
            mock(UpdateApplicationStatusRequest.class);

        when(request.status())
            .thenReturn(ApplicationStatus.SCREENING);

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> service.updateStatus(
                1L, 1L, 1L, request
            )
        );

        assertEquals(
            HttpStatus.NOT_FOUND,
            exception.getStatusCode()
        );

        verifyNoInteractions(historyRepository);
    }
}