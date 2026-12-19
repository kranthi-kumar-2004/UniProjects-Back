package com.example.uniprojects.repository;

import com.example.uniprojects.entity.SupportMessage;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SupportMessageRepository
        extends JpaRepository<SupportMessage, Long> {

    List<SupportMessage>
    findByConversation_IdOrderByCreatedAtAsc(Long conversationId);

    Optional<SupportMessage>
    findTopByConversation_IdOrderByCreatedAtDesc(Long conversationId);

    long countByConversation_IdAndSenderRoleAndReadFalse(
            Long conversationId,
            String senderRole
    );

    @Modifying
    @Query("""
        UPDATE SupportMessage m
        SET m.read = true
        WHERE m.conversation.id = :conversationId
        AND m.senderRole = :senderRole
        AND m.read = false
    """)
    void markMessagesAsRead(
            @Param("conversationId") Long conversationId,
            @Param("senderRole") String senderRole
    );
}