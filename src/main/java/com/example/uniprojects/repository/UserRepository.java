package com.example.uniprojects.repository;

import com.example.uniprojects.entity.User;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.example.uniprojects.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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
   long countByReferredBy_Id(Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM User u WHERE u.id = :id")
    Optional<User> findByIdForUpdate(@Param("id") Long id);
    long countByReferredByIsNotNull();
    boolean existsByMobileNumberAndIdNot(String mobileNumber, Long id);
    @Query("""
    SELECT u FROM User u
    WHERE u.role = :role
    AND (
        :keyword IS NULL
        OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR u.mobileNumber LIKE CONCAT('%', :keyword, '%')
    )
    ORDER BY u.createdAt DESC
""")
Page<User> searchStudents(
        @Param("keyword") String keyword,
        @Param("role") Role role,
        Pageable pageable
);
}