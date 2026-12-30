package com.hirestack.controller;

import com.hirestack.dto.*;
import com.hirestack.service.CommunicationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/companies/{companyId}/communications")
public class CommunicationController {

    private final CommunicationService service;

    public CommunicationController(
            CommunicationService service) {

        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommunicationResponse create(
            @PathVariable Long companyId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CommunicationRequest request) {

        return service.create(
            companyId,
            Long.valueOf(jwt.getSubject()),
            request
        );
    }

    @GetMapping
    public List<CommunicationResponse> getAll(
            @PathVariable Long companyId,
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return service.getAll(
            companyId,
            Long.valueOf(jwt.getSubject()),
            page,
            size
        );
    }

    @GetMapping("/{id}")
    public CommunicationResponse getById(
            @PathVariable Long companyId,
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        return service.getById(
            companyId,
            Long.valueOf(jwt.getSubject()),
            id
        );
    }

    @PostMapping("/{id}/deliver")
    public CommunicationEventResponse deliver(
            @PathVariable Long companyId,
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CommunicationDeliveryRequest request) {

        return service.deliver(
            companyId,
            Long.valueOf(jwt.getSubject()),
            id,
            request
        );
    }

    @GetMapping("/{id}/history")
    public List<CommunicationEventResponse> getHistory(
            @PathVariable Long companyId,
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return service.getHistory(
            companyId,
            Long.valueOf(jwt.getSubject()),
            id,
            page,
            size
        );
    }
}