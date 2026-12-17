package com.example.uniprojects.dto;

import com.example.uniprojects.enums.*;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProjectRequest {

    @NotBlank(message = "Project title is required")
    @Size(max = 200)
    private String projectTitle;

    @Size(max = 220)
    private String slug;

    @Size(max = 500)
    private String shortDescription;

    private String description;

    @NotNull(message = "Project type is required")
    private ProjectType projectType;

    private String category;

    private DifficultyLevel difficultyLevel;

    private DevelopmentType developmentType;

    @Positive(message = "Delivery days must be positive")
    private Integer expectedDeliveryDays;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.00")
    private BigDecimal price;

    private String thumbnailUrl;

    private String demoUrl;

    private String githubUrl;

    private Boolean available;

    private Boolean featured;

    private List<String> technologies;
}