package com.example.uniprojects.repository;

import com.example.uniprojects.entity.Project;
import com.example.uniprojects.enums.ProjectType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    Optional<Project> findBySlug(String slug);

    boolean existsBySlug(String slug);

    @Query("""
        SELECT p FROM Project p
        WHERE (:keyword IS NULL OR
            LOWER(p.projectTitle) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(p.shortDescription) LIKE LOWER(CONCAT('%', :keyword, '%')))
        AND (:category IS NULL OR p.category = :category)
        AND (:projectType IS NULL OR p.projectType = :projectType)
        AND (:available IS NULL OR p.available = :available)
        """)
    Page<Project> searchProjects(
            @Param("keyword") String keyword,
            @Param("category") String category,
            @Param("projectType") ProjectType projectType,
            @Param("available") Boolean available,
            Pageable pageable
    );
Page<Project> findByFeaturedTrueAndAvailableTrue(Pageable pageable);
    Page<Project> findByAvailableTrue(Pageable pageable);
}