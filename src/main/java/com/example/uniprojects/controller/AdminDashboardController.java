package com.example.uniprojects.controller;

import com.example.uniprojects.dto.AdminDashboardResponse;
import com.example.uniprojects.service.AdminDashboardService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminDashboardController {

    private final AdminDashboardService dashboardService;

    @GetMapping("/overview")
    public ResponseEntity<AdminDashboardResponse> getOverview() {

        return ResponseEntity.ok(
                dashboardService.getDashboardOverview()
        );
    }
}