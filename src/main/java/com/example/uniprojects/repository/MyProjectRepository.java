package com.example.uniprojects.repository;

import com.example.uniprojects.entity.MyProject;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MyProjectRepository extends JpaRepository<MyProject, Long> {

    List<MyProject> findByUser_IdOrderByCreatedAtDesc(Long userId);

    Optional<MyProject> findByIdAndUser_Id(Long id, Long userId);
}