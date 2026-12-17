package com.example.uniprojects.dto;

import com.example.uniprojects.enums.*;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectResponse {

    private Long id;

    private String projectTitle;

    private String slug;

    private String shortDescription;

    private String description;

    private ProjectType projectType;

    private String category;

    private DifficultyLevel difficultyLevel;

    private DevelopmentType developmentType;

    private Integer expectedDeliveryDays;

    private BigDecimal price;

    private String thumbnailUrl;

    private String demoUrl;

    private String githubUrl;

    private boolean available;

    private boolean featured;

    private List<String> technologies;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}