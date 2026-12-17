package com.example.uniprojects.repository;

import com.example.uniprojects.entity.WorkspaceResource;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkspaceResourceRepository
        extends JpaRepository<WorkspaceResource, Long> {

    List<WorkspaceResource> findByWorkspace_IdOrderByCreatedAtDesc(Long workspaceId);
}