package com.example.uniprojects.dto;

public record ReferralPreviewResponse(
        boolean valid,
        String fullName,
        String message
) {}