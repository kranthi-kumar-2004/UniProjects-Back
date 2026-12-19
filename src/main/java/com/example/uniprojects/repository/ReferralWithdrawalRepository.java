package com.example.uniprojects.repository;

import com.example.uniprojects.entity.ReferralWithdrawal;
import com.example.uniprojects.enums.WithdrawalStatus;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface ReferralWithdrawalRepository
        extends JpaRepository<ReferralWithdrawal, Long> {

    List<ReferralWithdrawal> findByUser_IdOrderByCreatedAtDesc(Long userId);

    List<ReferralWithdrawal> findAllByOrderByCreatedAtDesc();

    long countByStatus(WithdrawalStatus status);

    @Query("""
        SELECT COALESCE(SUM(w.amount), 0)
        FROM ReferralWithdrawal w
        WHERE w.user.id = :userId
        AND w.status IN :statuses
    """)
    BigDecimal getTotalWithdrawals(
            @Param("userId") Long userId,
            @Param("statuses") List<WithdrawalStatus> statuses
    );

    @Query("""
        SELECT COALESCE(SUM(w.amount), 0)
        FROM ReferralWithdrawal w
        WHERE w.status = :status
    """)
    BigDecimal getOverallWithdrawals(
            @Param("status") WithdrawalStatus status
    );
}