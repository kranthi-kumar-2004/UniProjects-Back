package com.example.uniprojects.dto;

import com.example.uniprojects.enums.CustomRequestStatus;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomProjectRequestResponse {

    private Long id;

    private Long userId;

    private String studentName;

    private String projectTitle;

    private String projectDescription;

    private List<String> requiredTechnologies;

    private String referenceUrl;

    private BigDecimal proposedBudget;

    private BigDecimal quotedPrice;

    private Integer expectedDeliveryDays;

    private CustomRequestStatus status;

    private String adminRemarks;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}