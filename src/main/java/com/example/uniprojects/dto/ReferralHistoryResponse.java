package com.example.uniprojects.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ReferralHistoryResponse(
        Long id,
        String studentName,
        String projectName,
        BigDecimal projectPrice,
        BigDecimal cashback,
        String status,
        LocalDateTime date
) {}