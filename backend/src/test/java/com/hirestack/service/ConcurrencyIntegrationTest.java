package com.hirestack.service;

import com.hirestack.dto.*;
import com.hirestack.entity.*;
import com.hirestack.repository.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;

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
class ConcurrencyIntegrationTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MembershipRepository membershipRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private ApplicationService applicationService;

    @Autowired
    private RecruitmentWorkflowService workflowService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private PlatformTransactionManager transactionManager;

    private Long companyId;
    private Long userId;
    private Long jobId;
    private Long candidateId;
    private Long secondCandidateId;

    @BeforeEach
    void setUp() {

        assertEquals(
            "hirestack_test",
            jdbc.queryForObject(
                "SELECT current_database()",
                String.class
            )
        );

        TransactionTemplate transaction =
            new TransactionTemplate(transactionManager);

        transaction.executeWithoutResult(status -> {

            String unique = UUID.randomUUID().toString();

            Company company = new Company();
            company.setName("Concurrency Test " + unique);

            company = companyRepository.saveAndFlush(company);
            companyId = company.getId();

            User user = new User();

            user.setFullName("Test HR Admin");
            user.setEmail(unique + "@example.com");

            user.setPasswordHash(
                passwordEncoder.encode("TestPassword@123")
            );

            user = userRepository.saveAndFlush(user);
            userId = user.getId();

            Membership membership = new Membership();

            membership.setCompany(company);
            membership.setUser(user);
            membership.setRole(Role.HR_ADMIN);

            membershipRepository.saveAndFlush(membership);

            Job job = new Job();

            job.setCompany(company);
            job.setTitle("Software Developer");
            job.setDescription("Concurrency test job");
            job.setLocation("Chennai");

            job.setEmploymentType(
                EmploymentType.values()[0]
            );

            job.setStatus(JobStatus.OPEN);
            job.setCreatedBy(user);

            job = jobRepository.saveAndFlush(job);
            jobId = job.getId();

            Candidate candidate = createCandidate(
                company, user, unique + "-one"
            );

            candidateId = candidate.getId();

            Candidate secondCandidate = createCandidate(
                company, user, unique + "-two"
            );

            secondCandidateId = secondCandidate.getId();
        });
    }

    private Candidate createCandidate(
            Company company,
            User user,
            String unique) {

        Candidate candidate = new Candidate();

        candidate.setCompany(company);
        candidate.setFullName("Test Candidate");

        candidate.setEmail(
            unique + "@example.com"
        );

        candidate.setLocation("Chennai");
        candidate.setSkills("Java, SQL, Spring Boot");
        candidate.setExperienceYears(2);
        candidate.setCreatedBy(user);

        return candidateRepository.saveAndFlush(candidate);
    }

    private ApplicationResponse createApplication(
            Long candidate) {

        ApplicationRequest request =
            new ApplicationRequest(
                jobId,
                candidate,
                "Concurrency test application",
                ApplicationSource.DIRECT
            );

        return applicationService.createApplication(
            companyId,
            userId,
            request
        );
    }

    private int createApplicationResult(
            Long candidate) {

        try {

            createApplication(candidate);
            return 201;

        } catch (ResponseStatusException e) {

            return e.getStatusCode().value();
        }
    }

    private int updateStatus(
            Long applicationId,
            ApplicationStatus status) {

        try {

            UpdateApplicationStatusRequest request =
                new UpdateApplicationStatusRequest(
                    status,
                    "Concurrency test update"
                );

            workflowService.updateStatus(
                companyId,
                userId,
                applicationId,
                request
            );

            return 200;

        } catch (ResponseStatusException e) {

            return e.getStatusCode().value();
        }
    }

    private List<Integer> runConcurrently(
            Callable<Integer> first,
            Callable<Integer> second) throws Exception {

        ExecutorService executor =
            Executors.newFixedThreadPool(2);

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        try {

            Future<Integer> one = executor.submit(() -> {

                ready.countDown();

                if (!start.await(10, TimeUnit.SECONDS)) {
                    throw new IllegalStateException(
                        "Start timeout"
                    );
                }

                return first.call();
            });

            Future<Integer> two = executor.submit(() -> {

                ready.countDown();

                if (!start.await(10, TimeUnit.SECONDS)) {
                    throw new IllegalStateException(
                        "Start timeout"
                    );
                }

                return second.call();
            });

            assertTrue(
                ready.await(10, TimeUnit.SECONDS)
            );

            start.countDown();

            return List.of(
                one.get(20, TimeUnit.SECONDS),
                two.get(20, TimeUnit.SECONDS)
            ).stream().sorted().toList();

        } finally {

            start.countDown();
            executor.shutdownNow();

            executor.awaitTermination(
                20, TimeUnit.SECONDS
            );
        }
    }

    // Test 1: Duplicate application prevention

    @Test
    void concurrentDuplicateApplicationCreation()
            throws Exception {

        List<Integer> results = runConcurrently(

            () -> createApplicationResult(candidateId),

            () -> createApplicationResult(candidateId)
        );

        assertEquals(
            List.of(201, 409),
            results
        );

        Long count = jdbc.queryForObject("""
            SELECT COUNT(*)
            FROM applications
            WHERE company_id = ?
            AND job_id = ?
            AND candidate_id = ?
            """,
            Long.class,
            companyId,
            jobId,
            candidateId
        );

        assertEquals(1L, count.longValue());
    }

    // Test 2: Simultaneous status updates

    @Test
    void concurrentSameStatusUpdates()
            throws Exception {

        Long applicationId =
            createApplication(candidateId).applicationId();

        List<Integer> results = runConcurrently(

            () -> updateStatus(
                applicationId,
                ApplicationStatus.SCREENING
            ),

            () -> updateStatus(
                applicationId,
                ApplicationStatus.SCREENING
            )
        );

        assertEquals(
            List.of(200, 400),
            results
        );

        Application application = applicationRepository
            .findById(applicationId)
            .orElseThrow();

        assertEquals(
            ApplicationStatus.SCREENING,
            application.getStatus()
        );

        assertEquals(
            1L,
            historyCount(applicationId)
        );
    }

    // Test 3: Conflicting final status updates

    @Test
    void concurrentConflictingTerminalUpdates()
            throws Exception {

        Long applicationId =
            createApplication(candidateId).applicationId();

        List<Integer> results = runConcurrently(

            () -> updateStatus(
                applicationId,
                ApplicationStatus.REJECTED
            ),

            () -> updateStatus(
                applicationId,
                ApplicationStatus.WITHDRAWN
            )
        );

        assertEquals(
            List.of(200, 400),
            results
        );

        Application application = applicationRepository
            .findById(applicationId)
            .orElseThrow();

        assertTrue(

            application.getStatus()
                == ApplicationStatus.REJECTED

            ||

            application.getStatus()
                == ApplicationStatus.WITHDRAWN
        );

        assertEquals(
            1L,
            historyCount(applicationId)
        );

        String recordedStatus = jdbc.queryForObject("""
            SELECT new_status
            FROM application_status_history
            WHERE application_id = ?
            """,
            String.class,
            applicationId
        );

        assertEquals(
            application.getStatus().name(),
            recordedStatus
        );
    }

    // Test 4: Independent concurrent updates

    @Test
    void concurrentIndependentApplications()
            throws Exception {

        Long firstId =
            createApplication(candidateId).applicationId();

        Long secondId =
            createApplication(secondCandidateId).applicationId();

        List<Integer> results = runConcurrently(

            () -> updateStatus(
                firstId,
                ApplicationStatus.SCREENING
            ),

            () -> updateStatus(
                secondId,
                ApplicationStatus.SCREENING
            )
        );

        assertEquals(
            List.of(200, 200),
            results
        );

        assertEquals(1L, historyCount(firstId));
        assertEquals(1L, historyCount(secondId));
    }

    private long historyCount(Long applicationId) {

        Long count = jdbc.queryForObject("""
            SELECT COUNT(*)
            FROM application_status_history
            WHERE company_id = ?
            AND application_id = ?
            """,
            Long.class,
            companyId,
            applicationId
        );

        return count;
    }

    // Remove only records created by this test

    @AfterEach
    void cleanUp() {

        if (companyId == null) {
            return;
        }

        assertEquals(
            "hirestack_test",
            jdbc.queryForObject(
                "SELECT current_database()",
                String.class
            )
        );

        TransactionTemplate transaction =
            new TransactionTemplate(transactionManager);

        transaction.executeWithoutResult(status -> {

            jdbc.update("""
                DELETE FROM application_status_history
                WHERE company_id = ?
                """, companyId);

            jdbc.update("""
                DELETE FROM applications
                WHERE company_id = ?
                """, companyId);

            jdbc.update("""
                DELETE FROM candidates
                WHERE company_id = ?
                """, companyId);

            jdbc.update("""
                DELETE FROM jobs
                WHERE company_id = ?
                """, companyId);

            if (userId != null) {

                membershipRepository
                    .findByCompanyIdAndUserId(
                        companyId,
                        userId
                    )
                    .ifPresent(membershipRepository::delete);

                membershipRepository.flush();

                userRepository.findById(userId)
                    .ifPresent(userRepository::delete);

                userRepository.flush();
            }

            companyRepository.findById(companyId)
                .ifPresent(companyRepository::delete);

            companyRepository.flush();
        });
    }
}