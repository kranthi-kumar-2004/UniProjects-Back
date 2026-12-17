package com.example.uniprojects.controller;

import com.example.uniprojects.dto.ProjectRequest;
import com.example.uniprojects.dto.ProjectResponse;

import com.example.uniprojects.enums.ProjectType;

import com.example.uniprojects.service.ProjectService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    // CREATE PROJECT - ADMIN
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProjectResponse> createProject(
            @Valid @RequestBody ProjectRequest request
    ) {

        ProjectResponse response =
                projectService.createProject(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // UPDATE PROJECT - ADMIN
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProjectResponse> updateProject(
            @PathVariable Long id,
            @Valid @RequestBody ProjectRequest request
    ) {

        return ResponseEntity.ok(
                projectService.updateProject(id, request)
        );
    }

    // GET PROJECT BY ID
    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponse> getProject(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                projectService.getProjectById(id)
        );
    }

    // GET ALL PROJECTS WITH FILTERS
    @GetMapping
    public ResponseEntity<Page<ProjectResponse>> getProjects(

            @RequestParam(required = false)
            String keyword,

            @RequestParam(required = false)
            String category,

            @RequestParam(required = false)
            ProjectType projectType,

            @RequestParam(required = false)
            Boolean available,

            @PageableDefault(size = 12, sort = "createdAt")
            Pageable pageable

    ) {

        return ResponseEntity.ok(
                projectService.getProjects(
                        keyword,
                        category,
                        projectType,
                        available,
                        pageable
                )
        );
    }

    // AVAILABLE PROJECTS
    @GetMapping("/available")
    public ResponseEntity<Page<ProjectResponse>> getAvailableProjects(
            @PageableDefault(size = 12) Pageable pageable
    ) {

        return ResponseEntity.ok(
                projectService.getAvailableProjects(pageable)
        );
    }

    // FEATURED PROJECTS
    @GetMapping("/featured")
    public ResponseEntity<Page<ProjectResponse>> getFeaturedProjects(
            @PageableDefault(size = 8) Pageable pageable
    ) {

        return ResponseEntity.ok(
                projectService.getFeaturedProjects(pageable)
        );
    }

    // DELETE PROJECT - ADMIN (SOFT DELETE)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteProject(
            @PathVariable Long id
    ) {

        projectService.deleteProject(id);

        return ResponseEntity.noContent().build();
    }
}