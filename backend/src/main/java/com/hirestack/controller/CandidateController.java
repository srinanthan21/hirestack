package com.hirestack.controller;

import com.hirestack.dto.*;
import com.hirestack.service.CandidateService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/companies/{companyId}/candidates")
public class CandidateController {

    private final CandidateService candidateService;

    public CandidateController(
            CandidateService candidateService) {

        this.candidateService = candidateService;
    }

    // Create candidate
    @PostMapping
    public ResponseEntity<CandidateResponse> createCandidate(
            @PathVariable Long companyId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CandidateRequest request) {

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(candidateService.createCandidate(
                companyId,
                Long.valueOf(jwt.getSubject()),
                request
            ));
    }

    // View all candidates
    @GetMapping
    public Page<CandidateResponse> getCandidates(
            @PathVariable Long companyId,
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return candidateService.getCandidates(
            companyId,
            Long.valueOf(jwt.getSubject()),
            page,
            size
        );
    }

    // View specific candidate
    @GetMapping("/{candidateId}")
    public CandidateResponse getCandidate(
            @PathVariable Long companyId,
            @PathVariable Long candidateId,
            @AuthenticationPrincipal Jwt jwt) {

        return candidateService.getCandidate(
            companyId,
            Long.valueOf(jwt.getSubject()),
            candidateId
        );
    }

    // Update candidate
    @PutMapping("/{candidateId}")
    public CandidateResponse updateCandidate(
            @PathVariable Long companyId,
            @PathVariable Long candidateId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CandidateRequest request) {

        return candidateService.updateCandidate(
            companyId,
            Long.valueOf(jwt.getSubject()),
            candidateId,
            request
        );
    }

    // Search by name
    @GetMapping("/search/name")
    public Page<CandidateResponse> searchByName(
            @PathVariable Long companyId,
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return candidateService.searchByName(
            companyId,
            Long.valueOf(jwt.getSubject()),
            name,
            page,
            size
        );
    }

    // Search by skills
    @GetMapping("/search/skills")
    public Page<CandidateResponse> searchBySkills(
            @PathVariable Long companyId,
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam String skills,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return candidateService.searchBySkills(
            companyId,
            Long.valueOf(jwt.getSubject()),
            skills,
            page,
            size
        );
    }
}