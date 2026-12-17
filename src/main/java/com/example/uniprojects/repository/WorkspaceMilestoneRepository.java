package com.example.uniprojects.repository;

import com.example.uniprojects.entity.WorkspaceMilestone;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkspaceMilestoneRepository
        extends JpaRepository<WorkspaceMilestone, Long> {

    List<WorkspaceMilestone> findByWorkspace_IdOrderByCreatedAtAsc(Long workspaceId);
}