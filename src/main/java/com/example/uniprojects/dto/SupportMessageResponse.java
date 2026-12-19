package com.example.uniprojects.dto;

import java.time.LocalDateTime;

public record SupportMessageResponse(
        Long id,
        Long senderId,
        String senderName,
        String senderRole,
        String message,
        boolean read,
        LocalDateTime createdAt
) {}