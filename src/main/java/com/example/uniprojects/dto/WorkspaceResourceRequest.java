package com.example.uniprojects.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WorkspaceResourceRequest {

    @NotBlank
    @Size(max = 150)
    private String title;

    @Size(max = 500)
    private String description;

    @NotBlank
    @Size(max = 1000)
    private String resourceUrl;

    @Size(max = 50)
    private String resourceType;
}