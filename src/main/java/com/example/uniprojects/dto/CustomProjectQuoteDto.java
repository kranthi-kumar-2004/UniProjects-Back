package com.example.uniprojects.dto;

import jakarta.validation.constraints.*;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomProjectQuoteDto {

    @NotNull(message = "Quoted price is required")
    @DecimalMin(value = "0.01", message = "Quoted price must be greater than zero")
    private BigDecimal quotedPrice;

    @NotNull(message = "Expected delivery days are required")
    @Positive(message = "Delivery days must be greater than zero")
    private Integer expectedDeliveryDays;

    private String adminRemarks;
}