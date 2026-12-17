package com.example.uniprojects.repository;

import com.example.uniprojects.entity.CustomProjectRequest;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomProjectRequestRepository
        extends JpaRepository<CustomProjectRequest, Long> {

    List<CustomProjectRequest> findByUser_IdOrderByCreatedAtDesc(Long userId);

    Optional<CustomProjectRequest> findByIdAndUser_Id(
            Long requestId,
            Long userId
    );

    List<CustomProjectRequest> findAllByOrderByCreatedAtDesc();
}