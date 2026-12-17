package com.example.uniprojects.service;

import com.example.uniprojects.dto.ProjectRequest;
import com.example.uniprojects.dto.ProjectResponse;

import com.example.uniprojects.entity.Project;
import com.example.uniprojects.entity.ProjectTechnology;

import com.example.uniprojects.repository.ProjectRepository;

import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional
public class ProjectService {

    private final ProjectRepository projectRepository;

    // CREATE PROJECT
    public ProjectResponse createProject(ProjectRequest request) {

        String slug = generateSlug(request.getSlug(), request.getProjectTitle());

        if (projectRepository.existsBySlug(slug)) {
            throw new IllegalArgumentException("Project slug already exists");
        }

        Project project = new Project();

        mapRequestToEntity(request, project);

        project.setSlug(slug);

        addTechnologies(project, request.getTechnologies());

        Project savedProject = projectRepository.save(project);

        return mapToResponse(savedProject);
    }

    // UPDATE PROJECT
    public ProjectResponse updateProject(Long id, ProjectRequest request) {

        Project project = getProjectEntity(id);

        String slug = generateSlug(request.getSlug(), request.getProjectTitle());

        projectRepository.findBySlug(slug).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new IllegalArgumentException("Project slug already exists");
            }
        });

        mapRequestToEntity(request, project);

        project.setSlug(slug);

        project.clearTechnologies();

        addTechnologies(project, request.getTechnologies());

        return mapToResponse(projectRepository.save(project));
    }

    // GET PROJECT BY ID
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long id) {

        Project project = getProjectEntity(id);

        return mapToResponse(project);
    }

    // GET ALL PROJECTS WITH FILTERS
    @Transactional(readOnly = true)
    public Page<ProjectResponse> getProjects(
            String keyword,
            String category,
            com.example.uniprojects.enums.ProjectType projectType,
            Boolean available,
            Pageable pageable
    ) {

        Page<Project> projects = projectRepository.searchProjects(
                normalize(keyword),
                normalize(category),
                projectType,
                available,
                pageable
        );

        return projects.map(this::mapToResponse);
    }

    // GET AVAILABLE PROJECTS
    @Transactional(readOnly = true)
    public Page<ProjectResponse> getAvailableProjects(Pageable pageable) {

        return projectRepository.findByAvailableTrue(pageable)
                .map(this::mapToResponse);
    }

    // DELETE PROJECT (SOFT DELETE)
    public void deleteProject(Long id) {

        Project project = getProjectEntity(id);

        project.setAvailable(false);

        projectRepository.save(project);
    }

    // FEATURED PROJECTS
    @Transactional(readOnly = true)
    public Page<ProjectResponse> getFeaturedProjects(Pageable pageable) {

        return projectRepository.searchProjects(
                null,
                null,
                null,
                true,
                pageable
        ).map(this::mapToResponse)
         .map(response -> response);
    }

    // FIND ENTITY
    private Project getProjectEntity(Long id) {

        return projectRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Project not found with ID: " + id
                        )
                );
    }

    // MAP REQUEST TO ENTITY
    private void mapRequestToEntity(
            ProjectRequest request,
            Project project
    ) {

        project.setProjectTitle(request.getProjectTitle());

        project.setShortDescription(request.getShortDescription());

        project.setDescription(request.getDescription());

        project.setProjectType(request.getProjectType());

        project.setCategory(request.getCategory());

        project.setDifficultyLevel(request.getDifficultyLevel());

        project.setDevelopmentType(request.getDevelopmentType());

        project.setExpectedDeliveryDays(request.getExpectedDeliveryDays());

        project.setPrice(request.getPrice());

        project.setThumbnailUrl(request.getThumbnailUrl());

        project.setDemoUrl(request.getDemoUrl());

        project.setGithubUrl(request.getGithubUrl());

        if (request.getAvailable() != null) {
            project.setAvailable(request.getAvailable());
        }

        if (request.getFeatured() != null) {
            project.setFeatured(request.getFeatured());
        }
    }

    // ADD TECHNOLOGIES
    private void addTechnologies(
            Project project,
            List<String> technologies
    ) {

        if (technologies == null) {
            return;
        }

        technologies.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(name -> !name.isEmpty())
                .distinct()
                .forEach(name -> {

                    ProjectTechnology technology =
                            ProjectTechnology.builder()
                                    .technologyName(name)
                                    .build();

                    project.addTechnology(technology);
                });
    }

    // MAP ENTITY TO RESPONSE
    private ProjectResponse mapToResponse(Project project) {

        List<String> technologies = project.getTechnologies()
                .stream()
                .map(ProjectTechnology::getTechnologyName)
                .toList();

        return ProjectResponse.builder()
                .id(project.getId())
                .projectTitle(project.getProjectTitle())
                .slug(project.getSlug())
                .shortDescription(project.getShortDescription())
                .description(project.getDescription())
                .projectType(project.getProjectType())
                .category(project.getCategory())
                .difficultyLevel(project.getDifficultyLevel())
                .developmentType(project.getDevelopmentType())
                .expectedDeliveryDays(project.getExpectedDeliveryDays())
                .price(project.getPrice())
                .thumbnailUrl(project.getThumbnailUrl())
                .demoUrl(project.getDemoUrl())
                .githubUrl(project.getGithubUrl())
                .available(project.isAvailable())
                .featured(project.isFeatured())
                .technologies(technologies)
                .createdAt(project.getCreatedAt())
                .updatedAt(project.getUpdatedAt())
                .build();
    }

    private String generateSlug(String requestedSlug, String title) {

        String value = requestedSlug == null || requestedSlug.isBlank()
                ? title
                : requestedSlug;

        return value.trim()
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
    }

    private String normalize(String value) {

        return value == null || value.isBlank()
                ? null
                : value.trim();
    }
}