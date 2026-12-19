package com.example.uniprojects.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record WithdrawalResponse(
        Long id,
        Long userId,
        String studentName,
        String email,
        BigDecimal amount,
        String upiId,
        String status,
        String adminRemarks,
        LocalDateTime createdAt,
        LocalDateTime processedAt
) {}