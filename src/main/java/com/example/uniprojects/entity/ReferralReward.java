package com.example.uniprojects.entity;

import com.example.uniprojects.enums.ReferralRewardStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "referral_rewards",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = "my_project_id"),
        @UniqueConstraint(columnNames = "payment_id")
    }
)
@Getter
@Setter
public class ReferralReward {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "referrer_id", nullable = false)
    private User referrer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "referred_user_id", nullable = false)
    private User referredUser;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "my_project_id", nullable = false, unique = true)
    private MyProject myProject;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_id", nullable = false, unique = true)
    private Payment payment;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal purchaseAmount;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal rewardPercentage;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal rewardAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReferralRewardStatus status;

    @CreationTimestamp
    private LocalDateTime createdAt;
}