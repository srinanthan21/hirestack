package com.hirestack.service;

import com.hirestack.entity.Membership;
import com.hirestack.entity.Role;
import com.hirestack.repository.MembershipRepository;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;

@Service
public class AuthorizationService {

    private final MembershipRepository membershipRepository;

    public AuthorizationService(
            MembershipRepository membershipRepository) {

        this.membershipRepository = membershipRepository;
    }

    public Membership requireMembership(
            Long companyId,
            Long userId) {

        return membershipRepository
            .findByCompanyIdAndUserId(companyId, userId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Access denied to this company"
            ));
    }

    public void requireRole(
            Long companyId,
            Long userId,
            Role... allowedRoles) {

        Membership membership =
            requireMembership(companyId, userId);

        boolean authorized = Arrays
            .asList(allowedRoles)
            .contains(membership.getRole());

        if (!authorized) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Insufficient permissions"
            );
        }
    }
}