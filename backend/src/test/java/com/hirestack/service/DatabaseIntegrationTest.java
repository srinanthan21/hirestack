package com.hirestack.service;

import com.hirestack.entity.*;
import com.hirestack.repository.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:postgresql://localhost:5432/hirestack_test",
    "spring.datasource.username=postgres",
    "spring.datasource.password=${HIRESTACK_TEST_DB_PASSWORD}",
    "spring.flyway.enabled=true",
    "spring.jpa.hibernate.ddl-auto=validate",
    "app.jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=",
    "app.jwt.expiration-ms=3600000"
})
@Transactional
class DatabaseIntegrationTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MembershipRepository membershipRepository;

    @Autowired
    private AuthorizationService authorizationService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Company companyOne;

    private Company companyTwo;

    private User user;

    @BeforeEach
    void setUp() {

        String database = jdbc.queryForObject(
            "SELECT current_database()",
            String.class
        );

        assertEquals("hirestack_test", database);

        companyOne = new Company();
        companyOne.setName("Test Company One");
        companyOne = companyRepository.saveAndFlush(companyOne);

        companyTwo = new Company();
        companyTwo.setName("Test Company Two");
        companyTwo = companyRepository.saveAndFlush(companyTwo);

        user = new User();
        user.setFullName("Test Recruiter");

        user.setEmail(
            UUID.randomUUID() + "@example.com"
        );

        user.setPasswordHash(
            passwordEncoder.encode("TestPassword@123")
        );

        user = userRepository.saveAndFlush(user);

        Membership membership = new Membership();

        membership.setCompany(companyOne);
        membership.setUser(user);
        membership.setRole(Role.RECRUITER);

        membershipRepository.saveAndFlush(membership);
    }

    @Test
    void membershipIsStoredInPostgreSQL() {

        Membership membership = membershipRepository
            .findByCompanyIdAndUserId(
                companyOne.getId(),
                user.getId()
            )
            .orElseThrow();

        assertEquals(
            Role.RECRUITER,
            membership.getRole()
        );
    }

    @Test
    void recruiterCanAccessOwnCompany() {

        assertDoesNotThrow(() ->
            authorizationService.requireRole(
                companyOne.getId(),
                user.getId(),
                Role.RECRUITER
            )
        );
    }

    @Test
    void recruiterCannotAccessAnotherCompany() {

        ResponseStatusException exception =
            assertThrows(
                ResponseStatusException.class,
                () -> authorizationService.requireMembership(
                    companyTwo.getId(),
                    user.getId()
                )
            );

        assertEquals(
            HttpStatus.FORBIDDEN,
            exception.getStatusCode()
        );
    }

    @Test
    void recruiterCannotPerformAdminOperations() {

        ResponseStatusException exception =
            assertThrows(
                ResponseStatusException.class,
                () -> authorizationService.requireRole(
                    companyOne.getId(),
                    user.getId(),
                    Role.HR_ADMIN
                )
            );

        assertEquals(
            HttpStatus.FORBIDDEN,
            exception.getStatusCode()
        );
    }
}