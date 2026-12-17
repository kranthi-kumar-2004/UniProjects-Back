package com.example.uniprojects.dto;

import jakarta.validation.constraints.*;

public record RegisterRequest(

        @NotBlank(message = "Full name is required")
        @Size(min = 3, max = 100, message = "Name must be between 3 and 100 characters")
        String fullName,

        @NotBlank(message = "College name is required")
        @Size(max = 200, message = "College name cannot exceed 200 characters")
        String collegeName,

        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email address")
        String email,

        @NotBlank(message = "Branch is required")
        String branch,

        @NotBlank(message = "Mobile number is required")
        @Pattern(
                regexp = "^[6-9][0-9]{9}$",
                message = "Enter a valid 10-digit Indian mobile number"
        )
        String mobileNumber,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
        String password,

        String referralCode

) {}