package com.hirestack.service;

import com.hirestack.dto.*;
import com.hirestack.entity.*;
import com.hirestack.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Locale;
import java.nio.charset.StandardCharsets;

@Service
public class EmployeeService {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final MembershipRepository membershipRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthorizationService authorizationService;

    public EmployeeService(
            UserRepository userRepository,
            CompanyRepository companyRepository,
            MembershipRepository membershipRepository,
            PasswordEncoder passwordEncoder,
            AuthorizationService authorizationService) {

        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.membershipRepository = membershipRepository;
        this.passwordEncoder = passwordEncoder;
        this.authorizationService = authorizationService;
    }

    @Transactional
    public EmployeeResponse createEmployee(
            Long companyId,
            Long adminId,
            CreateEmployeeRequest request) {

        // Only HR_ADMIN can create employees
        authorizationService.requireRole(
            companyId, adminId, Role.HR_ADMIN
        );

        // Restrict employee roles
        if (request.role() != Role.RECRUITER &&
            request.role() != Role.INTERVIEWER) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid employee role"
            );
        }

        String email = request.email()
            .trim()
            .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Email already registered"
            );
        }

        if (request.password()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Password is too long"
            );
        }

        Company company = companyRepository
            .findById(companyId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Company not found"
            ));

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPasswordHash(
            passwordEncoder.encode(request.password())
        );

        user = userRepository.save(user);

        Membership membership = new Membership();
        membership.setCompany(company);
        membership.setUser(user);
        membership.setRole(request.role());

        membershipRepository.save(membership);

        return toResponse(membership);
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> getEmployees(
            Long companyId,
            Long adminId) {

        authorizationService.requireRole(
            companyId, adminId, Role.HR_ADMIN
        );

        return membershipRepository
            .findByCompanyId(companyId)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    private EmployeeResponse toResponse(
            Membership membership) {

        return new EmployeeResponse(
            membership.getUser().getId(),
            membership.getCompany().getId(),
            membership.getUser().getFullName(),
            membership.getUser().getEmail(),
            membership.getRole().name()
        );
    }
}