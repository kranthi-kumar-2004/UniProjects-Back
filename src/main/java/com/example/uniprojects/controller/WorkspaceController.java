package com.example.uniprojects.controller;

import com.example.uniprojects.dto.*;
import com.example.uniprojects.service.WorkspaceService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workspaces")
@RequiredArgsConstructor
public class WorkspaceController {

    private final WorkspaceService workspaceService;

    // =====================================================
    // STUDENT WORKSPACES
    // =====================================================

    @GetMapping("/my-workspaces")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<MyProjectResponse>> getMyWorkspaces(
            Authentication authentication) {

        return ResponseEntity.ok(
                workspaceService.getStudentWorkspaces(
                        authentication.getName()
                )
        );
    }


    // =====================================================
    // ADMIN - ALL WORKSPACES
    // =====================================================

    @GetMapping("/admin/all-workspaces")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<MyProjectResponse>> getAllWorkspaces() {

        return ResponseEntity.ok(
                workspaceService.getAllWorkspaces()
        );
    }


    // =====================================================
    // STUDENT - GET RESOURCES
    // =====================================================

    @GetMapping("/{workspaceId}/resources")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<WorkspaceResourceResponse>> getResources(
            @PathVariable Long workspaceId,
            Authentication authentication) {

        return ResponseEntity.ok(
                workspaceService.getResources(
                        workspaceId,
                        authentication.getName()
                )
        );
    }


    // =====================================================
    // ADMIN - GET RESOURCES
    // =====================================================

    @GetMapping("/admin/{workspaceId}/resources")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<WorkspaceResourceResponse>> getAdminResources(
            @PathVariable Long workspaceId) {

        return ResponseEntity.ok(
                workspaceService.getAdminResources(workspaceId)
        );
    }


    // =====================================================
    // ADMIN - ADD RESOURCE
    // =====================================================

    @PostMapping("/admin/{workspaceId}/resources")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<WorkspaceResourceResponse> addResource(
            @PathVariable Long workspaceId,
            @Valid @RequestBody WorkspaceResourceRequest request,
            Authentication authentication) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(
                        workspaceService.addResource(
                                workspaceId,
                                request,
                                authentication.getName()
                        )
                );
    }


    // =====================================================
    // STUDENT - GET MILESTONES
    // =====================================================

    @GetMapping("/{workspaceId}/milestones")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<WorkspaceMilestoneResponse>> getMilestones(
            @PathVariable Long workspaceId,
            Authentication authentication) {

        return ResponseEntity.ok(
                workspaceService.getMilestones(
                        workspaceId,
                        authentication.getName()
                )
        );
    }


    // =====================================================
    // ADMIN - GET MILESTONES
    // =====================================================

    @GetMapping("/admin/{workspaceId}/milestones")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<WorkspaceMilestoneResponse>> getAdminMilestones(
            @PathVariable Long workspaceId) {

        return ResponseEntity.ok(
                workspaceService.getAdminMilestones(workspaceId)
        );
    }


    // =====================================================
    // ADMIN - ADD MILESTONE
    // =====================================================

    @PostMapping("/admin/{workspaceId}/milestones")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<WorkspaceMilestoneResponse> addMilestone(
            @PathVariable Long workspaceId,
            @Valid @RequestBody WorkspaceMilestoneRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(
                        workspaceService.addMilestone(
                                workspaceId,
                                request
                        )
                );
    }


    // =====================================================
    // ADMIN - UPDATE MILESTONE
    // =====================================================

    @PatchMapping("/admin/milestones/{milestoneId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<WorkspaceMilestoneResponse> updateMilestone(
            @PathVariable Long milestoneId,
            @RequestParam boolean completed) {

        return ResponseEntity.ok(
                workspaceService.updateMilestone(
                        milestoneId,
                        completed
                )
        );
    }


    // =====================================================
    // MESSAGES - STUDENT / ADMIN
    // =====================================================

    @GetMapping("/{workspaceId}/messages")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<List<WorkspaceMessageResponse>> getMessages(
            @PathVariable Long workspaceId,
            Authentication authentication) {

        boolean admin = isAdmin(authentication);

        return ResponseEntity.ok(
                workspaceService.getMessages(
                        workspaceId,
                        authentication.getName(),
                        admin
                )
        );
    }


    // =====================================================
    // SEND MESSAGE - STUDENT / ADMIN
    // =====================================================

    @PostMapping("/{workspaceId}/messages")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<WorkspaceMessageResponse> sendMessage(
            @PathVariable Long workspaceId,
            @Valid @RequestBody WorkspaceMessageRequest request,
            Authentication authentication) {

        boolean admin = isAdmin(authentication);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(
                        workspaceService.sendMessage(
                                workspaceId,
                                request,
                                authentication.getName(),
                                admin
                        )
                );
    }


    // =====================================================
    // COMMON
    // =====================================================

    private boolean isAdmin(Authentication authentication) {

        return authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                );
    }
}