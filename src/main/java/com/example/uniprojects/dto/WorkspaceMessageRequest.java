package com.example.uniprojects.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WorkspaceMessageRequest {

    @NotBlank
    @Size(max = 2000)
    private String message;
}