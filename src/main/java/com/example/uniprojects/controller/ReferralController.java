package com.example.uniprojects.controller;

import com.example.uniprojects.dto.*;
import com.example.uniprojects.service.ReferralService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/referrals")
@RequiredArgsConstructor
public class ReferralController {

    private final ReferralService referralService;

    // =========================================
    // STUDENT APIs
    // =========================================

    @GetMapping("/dashboard")
    public ResponseEntity<ReferralDashboardResponse> getDashboard(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                referralService.getDashboard(authentication.getName())
        );
    }

    @GetMapping("/history")
    public ResponseEntity<List<ReferralHistoryResponse>> getHistory(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                referralService.getHistory(authentication.getName())
        );
    }

    @PostMapping("/withdraw")
    public ResponseEntity<WithdrawalResponse> requestWithdrawal(
            Authentication authentication,
            @Valid @RequestBody WithdrawalRequestDto request
    ) {

        return ResponseEntity.ok(
                referralService.requestWithdrawal(
                        authentication.getName(),
                        request
                )
        );
    }

    @GetMapping("/withdrawals")
    public ResponseEntity<List<WithdrawalResponse>> getMyWithdrawals(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                referralService.getMyWithdrawals(authentication.getName())
        );
    }

    // =========================================
    // ADMIN APIs
    // =========================================

    @GetMapping("/admin/dashboard")
    public ResponseEntity<AdminReferralDashboardResponse> getAdminDashboard() {

        return ResponseEntity.ok(
                referralService.getAdminDashboard()
        );
    }

    @GetMapping("/admin/withdrawals")
    public ResponseEntity<List<WithdrawalResponse>> getAllWithdrawals() {

        return ResponseEntity.ok(
                referralService.getAllWithdrawals()
        );
    }

    @GetMapping("/admin/withdrawals/{id}")
    public ResponseEntity<WithdrawalResponse> getWithdrawal(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                referralService.getWithdrawal(id)
        );
    }

    @PatchMapping("/admin/withdrawals/{id}/approve")
    public ResponseEntity<WithdrawalResponse> approveWithdrawal(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                referralService.approveWithdrawal(id)
        );
    }

    @PatchMapping("/admin/withdrawals/{id}/reject")
    public ResponseEntity<WithdrawalResponse> rejectWithdrawal(
            @PathVariable Long id,
            @RequestParam(required = false) String remarks
    ) {

        return ResponseEntity.ok(
                referralService.rejectWithdrawal(id, remarks)
        );
    }

    @PatchMapping("/admin/withdrawals/{id}/paid")
    public ResponseEntity<WithdrawalResponse> markAsPaid(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                referralService.markAsPaid(id)
        );
    }
}   