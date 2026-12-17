package com.example.uniprojects.dto;

public record GoogleProfileResponse(
        String googleId,
        String fullName,
        String email,
        String picture
) {}