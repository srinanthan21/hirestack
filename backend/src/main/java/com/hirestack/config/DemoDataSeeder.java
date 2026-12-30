package com.hirestack.config;

import com.hirestack.dto.*;
import com.hirestack.entity.*;
import com.hirestack.repository.*;
import com.hirestack.service.*;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.nio.charset.StandardCharsets;

@Component
@Profile("demo")
public class DemoDataSeeder implements ApplicationRunner {

    private final CompanyRepository companyRepository;

    private final UserRepository userRepository;

    private final MembershipRepository membershipRepository;

    private final JobRepository jobRepository;

    private final CandidateRepository candidateRepository;

    private final ApplicationService applicationService;

    private final RecruitmentWorkflowService workflowService;

    private final PasswordEncoder passwordEncoder;

    @Value("${HIRESTACK_DEMO_PASSWORD:}")
    private String demoPassword;

    public DemoDataSeeder(
            CompanyRepository companyRepository,
            UserRepository userRepository,
            MembershipRepository membershipRepository,
            JobRepository jobRepository,
            CandidateRepository candidateRepository,
            ApplicationService applicationService,
            RecruitmentWorkflowService workflowService,
            PasswordEncoder passwordEncoder) {

        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
        this.membershipRepository = membershipRepository;
        this.jobRepository = jobRepository;
        this.candidateRepository = candidateRepository;
        this.applicationService = applicationService;
        this.workflowService = workflowService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {

        if (demoPassword.length() < 12 ||
            demoPassword.getBytes(
                StandardCharsets.UTF_8
            ).length > 72) {

            throw new IllegalStateException(
                "Set a valid HIRESTACK_DEMO_PASSWORD"
            );
        }

        String[] companies = {
            "Nexora Demo Technologies",
            "BluePeak Demo Solutions"
        };

        String[][] jobTitles = {
            {
                "Java Developer",
                "Frontend Developer",
                "Data Analyst"
            },
            {
                "Backend Developer",
                "Software Tester",
                "Full Stack Developer"
            }
        };

        String[] firstNames = {
            "Arun", "Priya", "Karthik", "Divya",
            "Rahul", "Meera", "Vijay", "Anjali",
            "Sanjay", "Kavya", "Ajay", "Sneha",
            "Rohan", "Nisha", "Vikram", "Isha",
            "Aditya", "Pooja", "Varun", "Neha"
        };

        String[] skills = {
            "Java, Spring Boot, SQL",
            "React, JavaScript, CSS",
            "Python, Machine Learning",
            "PostgreSQL, REST APIs",
            "Git, Java, Software Testing"
        };

        for (int c = 0; c < companies.length; c++) {

            String domain =
                "hirestack-demo" + (c + 1) + ".example";

            String adminEmail = "admin@" + domain;

            if (userRepository.existsByEmail(adminEmail)) {

                System.out.println(
                    "Demo company already exists: "
                    + companies[c]
                );

                continue;
            }

            Company company = new Company();
            company.setName(companies[c]);

            company = companyRepository.saveAndFlush(company);

            User admin = createUser(
                company,
                "Demo HR Admin",
                adminEmail,
                Role.HR_ADMIN
            );

            createUser(
                company,
                "Demo Recruiter",
                "recruiter@" + domain,
                Role.RECRUITER
            );

            createUser(
                company,
                "Demo Interviewer",
                "interviewer@" + domain,
                Role.INTERVIEWER
            );

            List<Job> jobs = new ArrayList<>();

            // Create three jobs per company

            for (String title : jobTitles[c]) {

                Job job = new Job();

                job.setCompany(company);
                job.setTitle(title);

                job.setDescription(
                    "Synthetic job opening for HireStack demonstration"
                );

                job.setLocation("Chennai");

                job.setEmploymentType(
                    EmploymentType.values()[0]
                );

                job.setStatus(JobStatus.OPEN);
                job.setCreatedBy(admin);

                jobs.add(
                    jobRepository.saveAndFlush(job)
                );
            }

            // Create twenty candidates per company

            for (int i = 0; i < 20; i++) {

                Candidate candidate = new Candidate();

                candidate.setCompany(company);

                candidate.setFullName(
                    firstNames[i] + " Demo"
                );

                candidate.setEmail(
                    "candidate" + (i + 1) + "@" + domain
                );

                candidate.setLocation("Chennai");

                candidate.setSkills(
                    skills[i % skills.length]
                );

                candidate.setExperienceYears(i % 6);

                candidate.setResumeFileName(
                    "demo_resume_" + (i + 1) + ".pdf"
                );

                candidate.setCreatedBy(admin);

                candidate =
                    candidateRepository.saveAndFlush(candidate);

                // Create two applications per candidate

                for (int j = 0; j < 2; j++) {

                    Job selectedJob =
                        jobs.get((i + j) % jobs.size());

                    ApplicationSource[] sources =
                        ApplicationSource.values();

                    ApplicationRequest request =
                        new ApplicationRequest(
                            selectedJob.getId(),
                            candidate.getId(),
                            "Synthetic demonstration application",
                            sources[(i + j) % sources.length]
                        );

                    ApplicationResponse response =
                        applicationService.createApplication(
                            company.getId(),
                            admin.getId(),
                            request
                        );

                    applyDemoWorkflow(
                        company.getId(),
                        admin.getId(),
                        response.applicationId(),
                        (i + j) % 6
                    );
                }
            }

            System.out.println(
                "Demo data generated for: " +
                company.getName()
            );
        }

        System.out.println(
            "HIRESTACK DEMO SEEDING COMPLETED"
        );
    }

    private User createUser(
            Company company,
            String fullName,
            String email,
            Role role) {

        User user = new User();

        user.setFullName(fullName);
        user.setEmail(email);

        user.setPasswordHash(
            passwordEncoder.encode(demoPassword)
        );

        user = userRepository.saveAndFlush(user);

        Membership membership = new Membership();

        membership.setCompany(company);
        membership.setUser(user);
        membership.setRole(role);

        membershipRepository.saveAndFlush(membership);

        return user;
    }

    private void applyDemoWorkflow(
            Long companyId,
            Long userId,
            Long applicationId,
            int stage) {

        switch (stage) {

            case 1 -> changeStatus(
                companyId, userId, applicationId,
                ApplicationStatus.SCREENING
            );

            case 2 -> {

                changeStatus(
                    companyId, userId, applicationId,
                    ApplicationStatus.SCREENING
                );

                changeStatus(
                    companyId, userId, applicationId,
                    ApplicationStatus.SHORTLISTED
                );
            }

            case 3 -> {

                changeStatus(
                    companyId, userId, applicationId,
                    ApplicationStatus.SCREENING
                );

                changeStatus(
                    companyId, userId, applicationId,
                    ApplicationStatus.SHORTLISTED
                );

                changeStatus(
                    companyId, userId, applicationId,
                    ApplicationStatus.INTERVIEW
                );
            }

            case 4 -> changeStatus(
                companyId, userId, applicationId,
                ApplicationStatus.REJECTED
            );

            case 5 -> changeStatus(
                companyId, userId, applicationId,
                ApplicationStatus.WITHDRAWN
            );

            default -> {
                // Keep the application at APPLIED
            }
        }
    }

    private void changeStatus(
            Long companyId,
            Long userId,
            Long applicationId,
            ApplicationStatus status) {

        workflowService.updateStatus(
            companyId,
            userId,
            applicationId,
            new UpdateApplicationStatusRequest(
                status,
                "Synthetic demo workflow"
            )
        );
    }
}