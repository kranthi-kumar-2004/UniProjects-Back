package com.example.uniprojects.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class WorkspaceMilestoneRequest {

    @NotBlank
    private String title;

    private String description;

    private LocalDate dueDate;
}