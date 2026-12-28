package com.hirestack.controller;

import com.hirestack.dto.*;
import com.hirestack.service.RecruitmentWorkflowService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(
    "/api/companies/{companyId}/applications"
)
public class RecruitmentWorkflowController {

    private final RecruitmentWorkflowService workflowService;

    public RecruitmentWorkflowController(
            RecruitmentWorkflowService workflowService) {

        this.workflowService = workflowService;
    }

    @PatchMapping("/{applicationId}/status")
    public ApplicationResponse updateStatus(
            @PathVariable Long companyId,
            @PathVariable Long applicationId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody
                UpdateApplicationStatusRequest request) {

        return workflowService.updateStatus(
            companyId,
            Long.valueOf(jwt.getSubject()),
            applicationId,
            request
        );
    }

    @GetMapping("/{applicationId}/history")
    public Page<ApplicationStatusHistoryResponse> getHistory(
            @PathVariable Long companyId,
            @PathVariable Long applicationId,
            @AuthenticationPrincipal Jwt jwt,
            @PageableDefault(size = 20) Pageable pageable) {

        return workflowService.getHistory(
            companyId,
            Long.valueOf(jwt.getSubject()),
            applicationId,
            pageable
        );
    }
}