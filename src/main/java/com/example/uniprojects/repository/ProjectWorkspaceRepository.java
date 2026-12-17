package com.example.uniprojects.repository;

import com.example.uniprojects.entity.ProjectWorkspace;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjectWorkspaceRepository
        extends JpaRepository<ProjectWorkspace, Long> {

    // Find workspace using purchased project ID
    Optional<ProjectWorkspace> findByMyProject_Id(Long myProjectId);

    // Find a specific workspace belonging to a student
    Optional<ProjectWorkspace> findByIdAndMyProject_User_Id(
            Long workspaceId,
            Long userId
    );

    // Find all workspaces belonging to a student
    List<ProjectWorkspace> findAllByMyProject_User_IdOrderByCreatedAtDesc(
            Long userId
    );
}