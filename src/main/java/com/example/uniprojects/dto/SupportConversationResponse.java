package com.example.uniprojects.dto;

import com.example.uniprojects.enums.SupportStatus;

import java.time.LocalDateTime;

public record SupportConversationResponse(
        Long id,
        Long studentId,
        String studentName,
        String studentEmail,
        String subject,
        SupportStatus status,
        long unreadCount,
        String lastMessage,
        LocalDateTime createdAt,
        LocalDateTime lastMessageAt
) {}