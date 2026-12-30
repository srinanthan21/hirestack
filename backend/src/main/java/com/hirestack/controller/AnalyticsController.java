package com.hirestack.controller;

import com.hirestack.service.AnalyticsService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/companies/{companyId}/analytics")
public class AnalyticsController {

    private final AnalyticsService service;

    public AnalyticsController(AnalyticsService service) {
        this.service = service;
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard(
            @PathVariable Long companyId,
            @AuthenticationPrincipal Jwt jwt) {

        return service.getDashboard(
            companyId, Long.valueOf(jwt.getSubject())
        );
    }

    @GetMapping("/pipeline")
    public List<Map<String, Object>> pipeline(
            @PathVariable Long companyId,
            @AuthenticationPrincipal Jwt jwt) {

        return service.getPipeline(
            companyId, Long.valueOf(jwt.getSubject())
        );
    }

    @GetMapping("/funnel")
    public List<Map<String, Object>> funnel(
            @PathVariable Long companyId,
            @AuthenticationPrincipal Jwt jwt) {

        return service.getFunnel(
            companyId, Long.valueOf(jwt.getSubject())
        );
    }

    @GetMapping("/time-to-hire")
    public Map<String, Object> timeToHire(
            @PathVariable Long companyId,
            @AuthenticationPrincipal Jwt jwt) {

        return service.getTimeToHire(
            companyId, Long.valueOf(jwt.getSubject())
        );
    }

    @GetMapping("/pending")
    public Map<String, Object> pending(
            @PathVariable Long companyId,
            @AuthenticationPrincipal Jwt jwt) {

        return service.getPendingActivities(
            companyId, Long.valueOf(jwt.getSubject())
        );
    }

    @GetMapping("/sources")
    public List<Map<String, Object>> sources(
            @PathVariable Long companyId,
            @AuthenticationPrincipal Jwt jwt) {

        return service.getSourceAnalytics(
            companyId, Long.valueOf(jwt.getSubject())
        );
    }
}