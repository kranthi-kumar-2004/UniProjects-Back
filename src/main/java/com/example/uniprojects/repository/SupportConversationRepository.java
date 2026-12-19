package com.example.uniprojects.repository;

import com.example.uniprojects.entity.SupportConversation;
import com.example.uniprojects.enums.SupportStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SupportConversationRepository
        extends JpaRepository<SupportConversation, Long> {

    List<SupportConversation>
    findByStudent_IdOrderByLastMessageAtDesc(Long studentId);

    List<SupportConversation>
    findAllByOrderByLastMessageAtDesc();

    Optional<SupportConversation> findByIdAndStudent_Id(
            Long id,
            Long studentId
    );

    long countByStatus(SupportStatus status);
}