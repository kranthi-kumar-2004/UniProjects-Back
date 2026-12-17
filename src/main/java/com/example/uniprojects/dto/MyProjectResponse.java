package com.example.uniprojects.dto;

import com.example.uniprojects.enums.MyProjectStatus;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MyProjectResponse {

    private Long id;

    private Long projectId;

    private String projectTitle;

    private String thumbnailUrl;

    private BigDecimal purchasePrice;

    private MyProjectStatus status;

    private Long workspaceId;

    private String workspaceStatus;

    private LocalDateTime expectedDeliveryDate;

    private LocalDateTime createdAt;
}