package com.example.uniprojects.repository;

import com.example.uniprojects.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // Find user by email
    Optional<User> findByEmail(String email);

    // Find user by mobile number
    Optional<User> findByMobileNumber(String mobileNumber);

    // Login using email or mobile number
    Optional<User> findByEmailOrMobileNumber(String email, String mobileNumber);

    // Check whether email already exists
    boolean existsByEmail(String email);

    // Check whether mobile number already exists
    boolean existsByMobileNumber(String mobileNumber);

    // Find user using referral code
    Optional<User> findByReferralCode(String referralCode);
    Optional<User> findByReferralCodeIgnoreCase(String referralCode);
    // Check whether referral code already exists
    boolean existsByReferralCode(String referralCode);
    Optional<User> findByGoogleId(String googleId);
    boolean existsByMobileNumberAndIdNot(String mobileNumber, Long id);
}