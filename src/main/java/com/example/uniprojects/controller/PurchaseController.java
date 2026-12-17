package com.example.uniprojects.controller;

import com.example.uniprojects.dto.MyProjectResponse;
import com.example.uniprojects.service.PurchaseService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/purchases")
@RequiredArgsConstructor
public class PurchaseController {

    private final PurchaseService purchaseService;

    // Purchase project
    @PostMapping("/{projectId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<MyProjectResponse> purchaseProject(
            @PathVariable Long projectId,
            Authentication authentication) {

        MyProjectResponse response =
                purchaseService.purchaseProject(
                        projectId,
                        authentication.getName()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Get all purchased projects
    @GetMapping("/my-projects")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<MyProjectResponse>> getMyProjects(
            Authentication authentication) {

        return ResponseEntity.ok(
                purchaseService.getMyProjects(
                        authentication.getName())
        );
    }

    // Get individual purchased project
    @GetMapping("/my-projects/{id}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<MyProjectResponse> getMyProject(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
                purchaseService.getMyProject(
                        id,
                        authentication.getName())
        );
    }
}