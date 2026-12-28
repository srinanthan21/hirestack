package com.hirestack.service;

import com.hirestack.dto.*;
import com.hirestack.entity.*;
import com.hirestack.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Locale;

@Service
public class CandidateService {

    private final CandidateRepository candidateRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final AuthorizationService authorizationService;

    public CandidateService(
            CandidateRepository candidateRepository,
            CompanyRepository companyRepository,
            UserRepository userRepository,
            AuthorizationService authorizationService) {

        this.candidateRepository = candidateRepository;
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
        this.authorizationService = authorizationService;
    }

    // Check user permissions
    private void checkPermission(
            Long companyId, Long userId) {

        authorizationService.requireRole(
            companyId,
            userId,
            Role.HR_ADMIN,
            Role.RECRUITER
        );
    }

    // Create candidate
    @Transactional
    public CandidateResponse createCandidate(
            Long companyId,
            Long userId,
            CandidateRequest request) {

        checkPermission(companyId, userId);

        String email = normalizeEmail(request.email());

        if (candidateRepository
                .existsByCompanyIdAndEmailIgnoreCase(
                    companyId, email)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Candidate email already exists"
            );
        }

        Company company = companyRepository
            .findById(companyId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Company not found"
            ));

        User user = userRepository
            .findById(userId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "User not found"
            ));

        Candidate candidate = new Candidate();

        candidate.setCompany(company);
        candidate.setCreatedBy(user);

        updateDetails(candidate, request);

        return saveCandidate(candidate);
    }

    // View all candidates
    @Transactional(readOnly = true)
    public Page<CandidateResponse> getCandidates(
            Long companyId,
            Long userId,
            int page,
            int size) {

        checkPermission(companyId, userId);

        return candidateRepository
            .findByCompanyId(
                companyId, createPageable(page, size))
            .map(this::toResponse);
    }

    // View a specific candidate
    @Transactional(readOnly = true)
    public CandidateResponse getCandidate(
            Long companyId,
            Long userId,
            Long candidateId) {

        checkPermission(companyId, userId);

        return toResponse(
            findCandidate(companyId, candidateId)
        );
    }

    // Update candidate
    @Transactional
    public CandidateResponse updateCandidate(
            Long companyId,
            Long userId,
            Long candidateId,
            CandidateRequest request) {

        checkPermission(companyId, userId);

        Candidate candidate =
            findCandidate(companyId, candidateId);

        String email = normalizeEmail(request.email());

        if (!candidate.getEmail().equalsIgnoreCase(email)
                && candidateRepository
                    .existsByCompanyIdAndEmailIgnoreCase(
                        companyId, email)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Candidate email already exists"
            );
        }

        updateDetails(candidate, request);

        return saveCandidate(candidate);
    }

    // Search candidates by name
    @Transactional(readOnly = true)
    public Page<CandidateResponse> searchByName(
            Long companyId,
            Long userId,
            String name,
            int page,
            int size) {

        checkPermission(companyId, userId);

        return candidateRepository
            .findByCompanyIdAndFullNameContainingIgnoreCase(
                companyId,
                name.trim(),
                createPageable(page, size)
            )
            .map(this::toResponse);
    }

    // Search candidates by skills
    @Transactional(readOnly = true)
    public Page<CandidateResponse> searchBySkills(
            Long companyId,
            Long userId,
            String skills,
            int page,
            int size) {

        checkPermission(companyId, userId);

        return candidateRepository
            .findByCompanyIdAndSkillsContainingIgnoreCase(
                companyId,
                skills.trim(),
                createPageable(page, size)
            )
            .map(this::toResponse);
    }

    // Find candidate within company
    private Candidate findCandidate(
            Long companyId, Long candidateId) {

        return candidateRepository
            .findByIdAndCompanyId(candidateId, companyId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Candidate not found"
            ));
    }

    // Pagination
    private Pageable createPageable(int page, int size) {

        if (page < 0 || size < 1 || size > 100) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid pagination parameters"
            );
        }

        return PageRequest.of(
            page,
            size,
            Sort.by("id").descending()
        );
    }

    // Normalize email
    private String normalizeEmail(String email) {

        return email.trim().toLowerCase(Locale.ROOT);
    }

    // Update candidate fields
    private void updateDetails(
            Candidate candidate,
            CandidateRequest request) {

        candidate.setFullName(request.fullName().trim());
        candidate.setEmail(normalizeEmail(request.email()));
        candidate.setPhone(request.phone());
        candidate.setLocation(request.location());
        candidate.setSkills(request.skills());
        candidate.setExperienceYears(
            request.experienceYears()
        );
        candidate.setResumeFileName(
            request.resumeFileName()
        );
    }

    // Save candidate
    private CandidateResponse saveCandidate(
            Candidate candidate) {

        try {

            return toResponse(
                candidateRepository.saveAndFlush(candidate)
            );

        } catch (DataIntegrityViolationException exception) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Candidate data conflicts with existing records"
            );
        }
    }

    // Convert entity to response
    private CandidateResponse toResponse(
            Candidate candidate) {

        return new CandidateResponse(

            candidate.getId(),
            candidate.getCompany().getId(),
            candidate.getFullName(),
            candidate.getEmail(),
            candidate.getPhone(),
            candidate.getLocation(),
            candidate.getSkills(),
            candidate.getExperienceYears(),
            candidate.getResumeFileName(),
            candidate.getCreatedBy().getId(),
            candidate.getCreatedAt(),
            candidate.getUpdatedAt()
        );
    }
}