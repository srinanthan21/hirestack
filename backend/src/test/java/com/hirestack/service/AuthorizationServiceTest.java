package com.hirestack.service;

import com.hirestack.entity.Membership;
import com.hirestack.entity.Role;
import com.hirestack.repository.MembershipRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthorizationServiceTest {

    private MembershipRepository membershipRepository;

    private AuthorizationService authorizationService;

    @BeforeEach
    void setUp() {

        membershipRepository =
            mock(MembershipRepository.class);

        authorizationService =
            new AuthorizationService(membershipRepository);
    }

    private void createMembership(Role role) {

        Membership membership = new Membership();
        membership.setRole(role);

        when(membershipRepository
            .findByCompanyIdAndUserId(1L, 1L))
            .thenReturn(Optional.of(membership));
    }

    @Test
    void hrAdminHasAccess() {

        createMembership(Role.HR_ADMIN);

        assertDoesNotThrow(() ->
            authorizationService.requireRole(
                1L, 1L, Role.HR_ADMIN
            )
        );
    }

    @Test
    void recruiterHasAccess() {

        createMembership(Role.RECRUITER);

        assertDoesNotThrow(() ->
            authorizationService.requireRole(
                1L, 1L, Role.RECRUITER
            )
        );
    }

    @Test
    void recruiterCannotPerformAdminOperation() {

        createMembership(Role.RECRUITER);

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> authorizationService.requireRole(
                1L, 1L, Role.HR_ADMIN
            )
        );

        assertEquals(
            HttpStatus.FORBIDDEN,
            exception.getStatusCode()
        );
    }

    @Test
    void interviewerCannotPerformAdminOperation() {

        createMembership(Role.INTERVIEWER);

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> authorizationService.requireRole(
                1L, 1L, Role.HR_ADMIN
            )
        );

        assertEquals(
            HttpStatus.FORBIDDEN,
            exception.getStatusCode()
        );
    }

    @Test
    void userCannotAccessAnotherCompany() {

        createMembership(Role.HR_ADMIN);

        when(membershipRepository
            .findByCompanyIdAndUserId(2L, 1L))
            .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> authorizationService.requireMembership(
                2L, 1L
            )
        );

        assertEquals(
            HttpStatus.FORBIDDEN,
            exception.getStatusCode()
        );
    }

    @Test
    void multipleAllowedRolesWork() {

        createMembership(Role.RECRUITER);

        assertDoesNotThrow(() ->
            authorizationService.requireRole(
                1L,
                1L,
                Role.HR_ADMIN,
                Role.RECRUITER
            )
        );
    }
}