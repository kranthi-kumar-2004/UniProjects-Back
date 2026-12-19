package com.example.uniprojects.dto;

import com.example.uniprojects.enums.SupportStatus;

public record SupportStatusRequest(
        SupportStatus status
) {}