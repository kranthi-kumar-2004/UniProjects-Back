package com.example.uniprojects.dto;

public record UpdateUserProfileRequest(
        String fullName,
        String collegeName,
        String branch,
        String mobileNumber
) {
}