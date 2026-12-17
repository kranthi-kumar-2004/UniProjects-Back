package com.example.uniprojects.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class WorkspaceResourceResponse {
    private Long id;
    private String title;
    private String description;
    private String resourceUrl;
    private String resourceType;
    private String uploadedBy;
    private LocalDateTime createdAt;
}