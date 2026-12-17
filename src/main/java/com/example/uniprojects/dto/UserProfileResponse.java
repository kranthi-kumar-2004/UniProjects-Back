package com.example.uniprojects.dto;

public record UserProfileResponse(
        Long id,
        String fullName,
        String collegeName,
        String branch,
        String email,
        String role,
        String referralCode,
        String mobileNumber
) {
}