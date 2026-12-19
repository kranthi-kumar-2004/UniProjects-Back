package com.example.uniprojects.dto;

import java.math.BigDecimal;

public record AdminReferralDashboardResponse(
        long totalReferredStudents,
        long successfulPurchases,
        BigDecimal totalCashbackGenerated,
        BigDecimal totalCashbackPaid,
        BigDecimal pendingWithdrawalAmount,
        BigDecimal approvedWithdrawalAmount,
        BigDecimal availableCashbackLiability,
        long pendingRequests,
        long approvedRequests,
        long rejectedRequests,
        long paidRequests
) {}