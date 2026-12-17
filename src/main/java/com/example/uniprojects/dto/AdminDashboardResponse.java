package com.example.uniprojects.dto;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class AdminDashboardResponse {

    private long totalStudents;

    private long totalProjects;
    private long availableProjects;

    private long totalPurchases;
    private long activeProjects;
    private long completedProjects;
    private long pendingPurchases;

    private long pendingPayments;
    private long successfulPayments;
    private long failedPayments;

    private BigDecimal totalRevenue;
}