package com.example.uniprojects.service;

import com.example.uniprojects.dto.*;
import com.example.uniprojects.entity.*;
import com.example.uniprojects.enums.*;
import com.example.uniprojects.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReferralService {

    private final UserRepository userRepository;
    private final ReferralRewardRepository rewardRepository;
    private final ReferralWithdrawalRepository withdrawalRepository;

    private static final BigDecimal REWARD_PERCENTAGE =
            new BigDecimal("5.00");

    // =========================================
    // VERIFY REFERRAL CODE
    // =========================================

    public ReferralPreviewResponse verifyReferralCode(String code) {

        if (code == null || code.isBlank()) {
            return new ReferralPreviewResponse(
                    false,
                    null,
                    "Enter a referral code"
            );
        }

        return userRepository.findByReferralCodeIgnoreCase(code.trim())
                .map(user -> new ReferralPreviewResponse(
                        true,
                        user.getFullName(),
                        "Referral code applied successfully"
                ))
                .orElseGet(() -> new ReferralPreviewResponse(
                        false,
                        null,
                        "Invalid referral code"
                ));
    }

    // =========================================
    // CREATE REFERRAL REWARD
    // =========================================

    @Transactional
    public void createRewardForPurchase(
            User purchasedUser,
            MyProject myProject,
            Payment payment
    ) {

        User referrer = purchasedUser.getReferredBy();

        if (referrer == null) {
            return;
        }

        if (referrer.getId().equals(purchasedUser.getId())) {
            return;
        }

        if (payment.getPaymentStatus() != PaymentStatus.SUCCESS) {
            return;
        }

        if (rewardRepository.existsByMyProject_Id(myProject.getId())) {
            return;
        }

        BigDecimal purchaseAmount = payment.getAmount();

        if (purchaseAmount == null ||
                purchaseAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        BigDecimal cashback = purchaseAmount
                .multiply(REWARD_PERCENTAGE)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

        ReferralReward reward = new ReferralReward();

        reward.setReferrer(referrer);
        reward.setReferredUser(purchasedUser);
        reward.setMyProject(myProject);
        reward.setPayment(payment);
        reward.setPurchaseAmount(purchaseAmount);
        reward.setRewardPercentage(REWARD_PERCENTAGE);
        reward.setRewardAmount(cashback);
        reward.setStatus(ReferralRewardStatus.CREDITED);

        rewardRepository.save(reward);
    }

    // =========================================
    // STUDENT DASHBOARD
    // =========================================

    @Transactional(readOnly = true)
    public ReferralDashboardResponse getDashboard(String email) {

        User user = getUserByEmail(email);

        Long userId = user.getId();

        BigDecimal lifetimeEarnings = getRewardTotal(userId);

        BigDecimal paidWithdrawals = getWithdrawalTotal(
                userId,
                List.of(WithdrawalStatus.PAID)
        );

        BigDecimal reservedWithdrawals = getWithdrawalTotal(
                userId,
                List.of(
                        WithdrawalStatus.PENDING,
                        WithdrawalStatus.APPROVED
                )
        );

        BigDecimal availableBalance = lifetimeEarnings
                .subtract(paidWithdrawals)
                .subtract(reservedWithdrawals);

        List<ReferralHistoryResponse> history =
                rewardRepository
                        .findByReferrer_IdOrderByCreatedAtDesc(userId)
                        .stream()
                        .map(this::mapHistory)
                        .toList();

        return new ReferralDashboardResponse(
                user.getReferralCode(),
                REWARD_PERCENTAGE,
                userRepository.countByReferredBy_Id(userId),
                history.size(),
                lifetimeEarnings,
                availableBalance,
                paidWithdrawals,
                reservedWithdrawals,
                history
        );
    }

    // =========================================
    // STUDENT REFERRAL HISTORY
    // =========================================

    @Transactional(readOnly = true)
    public List<ReferralHistoryResponse> getHistory(String email) {

        User user = getUserByEmail(email);

        return rewardRepository
                .findByReferrer_IdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::mapHistory)
                .toList();
    }

    // =========================================
    // STUDENT WITHDRAWAL REQUEST
    // =========================================

    @Transactional
    public WithdrawalResponse requestWithdrawal(
            String email,
            WithdrawalRequestDto request
    ) {

        User currentUser = getUserByEmail(email);

        // Lock user row to prevent concurrent withdrawal requests.
        User user = userRepository.findByIdForUpdate(currentUser.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        BigDecimal amount = request.amount();

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid withdrawal amount"
            );
        }

        BigDecimal lifetimeEarnings = getRewardTotal(user.getId());

        BigDecimal paidWithdrawals = getWithdrawalTotal(
                user.getId(),
                List.of(WithdrawalStatus.PAID)
        );

        BigDecimal reservedWithdrawals = getWithdrawalTotal(
                user.getId(),
                List.of(
                        WithdrawalStatus.PENDING,
                        WithdrawalStatus.APPROVED
                )
        );

        BigDecimal availableBalance = lifetimeEarnings
                .subtract(paidWithdrawals)
                .subtract(reservedWithdrawals);

        if (amount.compareTo(availableBalance) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Insufficient cashback balance"
            );
        }

        if (request.upiId() == null || request.upiId().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "UPI ID is required"
            );
        }

        ReferralWithdrawal withdrawal = new ReferralWithdrawal();

        withdrawal.setUser(user);
        withdrawal.setAmount(
                amount.setScale(2, RoundingMode.HALF_UP)
        );
        withdrawal.setUpiId(request.upiId().trim());
        withdrawal.setStatus(WithdrawalStatus.PENDING);

        withdrawalRepository.save(withdrawal);

        return mapWithdrawal(withdrawal);
    }

    // =========================================
    // STUDENT WITHDRAWAL HISTORY
    // =========================================

    @Transactional(readOnly = true)
    public List<WithdrawalResponse> getMyWithdrawals(String email) {

        User user = getUserByEmail(email);

        return withdrawalRepository
                .findByUser_IdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::mapWithdrawal)
                .toList();
    }

    // =========================================
    // ADMIN DASHBOARD
    // =========================================

    @Transactional(readOnly = true)
    public AdminReferralDashboardResponse getAdminDashboard() {

        BigDecimal generated = rewardRepository.getOverallRewards(
                ReferralRewardStatus.CREDITED
        );

        BigDecimal paid = withdrawalRepository.getOverallWithdrawals(
                WithdrawalStatus.PAID
        );

        BigDecimal pending = withdrawalRepository.getOverallWithdrawals(
                WithdrawalStatus.PENDING
        );

        BigDecimal approved = withdrawalRepository.getOverallWithdrawals(
                WithdrawalStatus.APPROVED
        );

        BigDecimal liability = generated.subtract(paid);

        return new AdminReferralDashboardResponse(

                userRepository.countByReferredByIsNotNull(),

                rewardRepository.count(),

                generated,

                paid,

                pending,

                approved,

                liability,

                withdrawalRepository.countByStatus(
                        WithdrawalStatus.PENDING
                ),

                withdrawalRepository.countByStatus(
                        WithdrawalStatus.APPROVED
                ),

                withdrawalRepository.countByStatus(
                        WithdrawalStatus.REJECTED
                ),

                withdrawalRepository.countByStatus(
                        WithdrawalStatus.PAID
                )
        );
    }

    // =========================================
    // ADMIN: ALL WITHDRAWALS
    // =========================================

    @Transactional(readOnly = true)
    public List<WithdrawalResponse> getAllWithdrawals() {

        return withdrawalRepository
                .findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapWithdrawal)
                .toList();
    }

    // =========================================
    // ADMIN: SINGLE WITHDRAWAL
    // =========================================

    @Transactional(readOnly = true)
    public WithdrawalResponse getWithdrawal(Long id) {

        return mapWithdrawal(getWithdrawalById(id));
    }

    // =========================================
    // ADMIN: APPROVE WITHDRAWAL
    // =========================================

    @Transactional
    public WithdrawalResponse approveWithdrawal(Long id) {

        ReferralWithdrawal withdrawal = getWithdrawalById(id);

        if (withdrawal.getStatus() != WithdrawalStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only pending withdrawals can be approved"
            );
        }

        withdrawal.setStatus(WithdrawalStatus.APPROVED);
        withdrawal.setProcessedAt(LocalDateTime.now());
        withdrawal.setAdminRemarks("Withdrawal approved");

        return mapWithdrawal(withdrawal);
    }

    // =========================================
    // ADMIN: REJECT WITHDRAWAL
    // =========================================

    @Transactional
    public WithdrawalResponse rejectWithdrawal(
            Long id,
            String remarks
    ) {

        ReferralWithdrawal withdrawal = getWithdrawalById(id);

        if (withdrawal.getStatus() != WithdrawalStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only pending withdrawals can be rejected"
            );
        }

        withdrawal.setStatus(WithdrawalStatus.REJECTED);
        withdrawal.setProcessedAt(LocalDateTime.now());

        withdrawal.setAdminRemarks(
                remarks == null || remarks.isBlank()
                        ? "Withdrawal rejected"
                        : remarks.trim()
        );

        return mapWithdrawal(withdrawal);
    }

    // =========================================
    // ADMIN: MARK WITHDRAWAL AS PAID
    // =========================================

    @Transactional
    public WithdrawalResponse markAsPaid(Long id) {

        ReferralWithdrawal withdrawal = getWithdrawalById(id);

        if (withdrawal.getStatus() != WithdrawalStatus.APPROVED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only approved withdrawals can be marked as paid"
            );
        }

        withdrawal.setStatus(WithdrawalStatus.PAID);
        withdrawal.setProcessedAt(LocalDateTime.now());
        withdrawal.setAdminRemarks("Payment completed");

        return mapWithdrawal(withdrawal);
    }

    // =========================================
    // HELPER METHODS
    // =========================================

    private User getUserByEmail(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));
    }

    private ReferralWithdrawal getWithdrawalById(Long id) {

        return withdrawalRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Withdrawal not found"
                ));
    }

    private BigDecimal getRewardTotal(Long userId) {

        BigDecimal result = rewardRepository.getTotalRewards(
                userId,
                ReferralRewardStatus.CREDITED
        );

        return result == null ? BigDecimal.ZERO : result;
    }

    private BigDecimal getWithdrawalTotal(
            Long userId,
            List<WithdrawalStatus> statuses
    ) {

        BigDecimal result = withdrawalRepository.getTotalWithdrawals(
                userId,
                statuses
        );

        return result == null ? BigDecimal.ZERO : result;
    }

    private ReferralHistoryResponse mapHistory(ReferralReward reward) {

        return new ReferralHistoryResponse(
                reward.getId(),
                reward.getReferredUser().getFullName(),
                reward.getMyProject().getProject().getProjectTitle(),
                reward.getPurchaseAmount(),
                reward.getRewardAmount(),
                reward.getStatus().name(),
                reward.getCreatedAt()
        );
    }

    private WithdrawalResponse mapWithdrawal(
            ReferralWithdrawal withdrawal
    ) {

        return new WithdrawalResponse(
                withdrawal.getId(),
                withdrawal.getUser().getId(),
                withdrawal.getUser().getFullName(),
                withdrawal.getUser().getEmail(),
                withdrawal.getAmount(),
                withdrawal.getUpiId(),
                withdrawal.getStatus().name(),
                withdrawal.getAdminRemarks(),
                withdrawal.getCreatedAt(),
                withdrawal.getProcessedAt()
        );
    }
}