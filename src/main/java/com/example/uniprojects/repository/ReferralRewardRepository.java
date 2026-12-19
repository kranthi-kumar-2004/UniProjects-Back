package com.example.uniprojects.repository;

import com.example.uniprojects.entity.ReferralReward;
import com.example.uniprojects.enums.ReferralRewardStatus;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface ReferralRewardRepository
        extends JpaRepository<ReferralReward, Long> {

    List<ReferralReward> findByReferrer_IdOrderByCreatedAtDesc(Long userId);

    boolean existsByMyProject_Id(Long myProjectId);

    long countByReferrer_Id(Long userId);

    @Query("""
        SELECT COALESCE(SUM(r.rewardAmount), 0)
        FROM ReferralReward r
        WHERE r.referrer.id = :userId
        AND r.status = :status
    """)
    BigDecimal getTotalRewards(
            @Param("userId") Long userId,
            @Param("status") ReferralRewardStatus status
    );

    @Query("""
        SELECT COALESCE(SUM(r.rewardAmount), 0)
        FROM ReferralReward r
        WHERE r.status = :status
    """)
    BigDecimal getOverallRewards(
            @Param("status") ReferralRewardStatus status
    );
}