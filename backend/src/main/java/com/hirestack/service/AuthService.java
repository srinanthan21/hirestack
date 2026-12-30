package com.hirestack.service;

import com.hirestack.dto.*;
import com.hirestack.entity.*;
import com.hirestack.repository.*;
import com.hirestack.security.JwtService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.Locale;
import java.nio.charset.StandardCharsets;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final MembershipRepository membershipRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            CompanyRepository companyRepository,
            MembershipRepository membershipRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.membershipRepository = membershipRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // User Registration
    @Transactional
    public RegisterResponse register(RegisterRequest request) {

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

        // Create company
        Company company = new Company();
        company.setName(request.companyName().trim());
        company = companyRepository.save(company);

        // Create user
        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(email);

        user.setPasswordHash(
            passwordEncoder.encode(request.password())
        );

        user = userRepository.save(user);

        // Assign HR_ADMIN role
        Membership membership = new Membership();
        membership.setCompany(company);
        membership.setUser(user);
        membership.setRole(Role.HR_ADMIN);

        membershipRepository.save(membership);

        return new RegisterResponse(
            user.getId(),
            company.getId(),
            user.getFullName(),
            user.getEmail(),
            membership.getRole().name(),
            "Registration successful"
        );
    }

    // User Login with JWT Authentication
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (request.password()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password"
            );
        }

        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password"
            ));

        String storedHash = user.getPasswordHash();

        if (storedHash == null || storedHash.isBlank()) {

            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password"
            );
        }

        boolean passwordMatches = passwordEncoder.matches(
            request.password(),
            storedHash
        );

        if (!passwordMatches) {

            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password"
            );
        }

        // Generate JWT token
        String token = jwtService.generateToken(user);

        return new LoginResponse(
            user.getId(),
            user.getFullName(),
            user.getEmail(),
            token,
            "Bearer",
            "Login successful"
        );
    }
}