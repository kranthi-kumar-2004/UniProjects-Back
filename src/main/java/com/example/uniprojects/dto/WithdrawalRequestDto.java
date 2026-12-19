package com.example.uniprojects.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record WithdrawalRequestDto(

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "1.00", message = "Minimum withdrawal is ₹1")
        BigDecimal amount,

        @NotBlank(message = "UPI ID is required")
        @Size(max = 100, message = "UPI ID is too long")
        String upiId

) {}