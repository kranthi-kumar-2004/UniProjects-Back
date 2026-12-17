package com.example.uniprojects.dto;

import jakarta.validation.constraints.*;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomProjectRequestDto {

    @NotBlank(message = "Project title is required")
    @Size(max = 200)
    private String projectTitle;

    @NotBlank(message = "Project description is required")
    private String projectDescription;

    private List<@NotBlank String> requiredTechnologies;

    private String referenceUrl;

    @DecimalMin(value = "0.00", message = "Budget cannot be negative")
    private BigDecimal proposedBudget;
}