package com.hirestack.controller;

import com.hirestack.entity.Membership;
import com.hirestack.entity.Role;
import com.hirestack.service.AuthorizationService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {

    private final AuthorizationService authorizationService;

    public CompanyController(
            AuthorizationService authorizationService) {

        this.authorizationService = authorizationService;
    }

    // Check company membership
    @GetMapping("/{companyId}/access")
    public Map<String, Object> checkAccess(
            @PathVariable Long companyId,
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = Long.valueOf(jwt.getSubject());

        Membership membership =
            authorizationService.requireMembership(
                companyId, userId
            );

        return Map.of(
            "companyId", companyId,
            "userId", userId,
            "role", membership.getRole().name(),
            "message", "Company access granted"
        );
    }

    // Check HR_ADMIN permission
    @GetMapping("/{companyId}/admin")
    public Map<String, Object> adminAccess(
            @PathVariable Long companyId,
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = Long.valueOf(jwt.getSubject());

        authorizationService.requireRole(
            companyId,
            userId,
            Role.HR_ADMIN
        );

        return Map.of(
            "companyId", companyId,
            "userId", userId,
            "message", "HR Admin access granted"
        );
    }
}