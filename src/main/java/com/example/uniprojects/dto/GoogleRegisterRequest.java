package com.example.uniprojects.dto;

import jakarta.validation.constraints.*;

public record GoogleRegisterRequest(

        @NotBlank(message = "Google credential is required")
        String credential,

        @NotBlank(message = "College name is required")
        @Size(max = 200)
        String collegeName,

        @NotBlank(message = "Branch is required")
        String branch,

        @NotBlank(message = "Mobile number is required")
        @Pattern(
                regexp = "^[6-9][0-9]{9}$",
                message = "Enter a valid 10-digit Indian mobile number"
        )
        String mobileNumber,

        String referralCode

) {}