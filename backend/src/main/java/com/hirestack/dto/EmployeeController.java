package com.hirestack.controller;

import com.hirestack.dto.*;
import com.hirestack.service.EmployeeService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/companies/{companyId}/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(
            EmployeeService employeeService) {

        this.employeeService = employeeService;
    }

    @PostMapping
    public ResponseEntity<EmployeeResponse> createEmployee(
            @PathVariable Long companyId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateEmployeeRequest request) {

        Long adminId = Long.valueOf(jwt.getSubject());

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(employeeService.createEmployee(
                companyId, adminId, request
            ));
    }

    @GetMapping
    public List<EmployeeResponse> getEmployees(
            @PathVariable Long companyId,
            @AuthenticationPrincipal Jwt jwt) {

        Long adminId = Long.valueOf(jwt.getSubject());

        return employeeService.getEmployees(
            companyId, adminId
        );
    }
}