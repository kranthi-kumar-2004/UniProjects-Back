package com.example.uniprojects.dto;

import java.math.BigDecimal;
import java.util.List;

public record ReferralDashboardResponse(
        String referralCode,
        BigDecimal rewardPercentage,
        long totalReferrals,
        long successfulPurchases,
        BigDecimal lifetimeEarnings,
        BigDecimal availableBalance,
        BigDecimal withdrawnAmount,
        BigDecimal pendingWithdrawals,
        List<ReferralHistoryResponse> history
) {}