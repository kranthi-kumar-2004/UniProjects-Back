package com.example.uniprojects.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class WorkspaceMessageResponse {
    private Long id;
    private String senderName;
    private String senderRole;
    private String message;
    private boolean read;
    private LocalDateTime createdAt;
}