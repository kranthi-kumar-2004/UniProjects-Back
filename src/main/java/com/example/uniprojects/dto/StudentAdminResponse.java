package com.example.uniprojects.dto;

import java.time.LocalDateTime;

public record StudentAdminResponse(
        Long id,
        String fullName,
        String email,
        String mobileNumber,
        String collegeName,
        String branch,
        String referralCode,
        String role,
        boolean active,
        LocalDateTime createdAt
) {}