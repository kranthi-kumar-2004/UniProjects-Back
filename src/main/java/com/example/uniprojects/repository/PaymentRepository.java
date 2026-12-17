package com.example.uniprojects.repository;

import com.example.uniprojects.entity.Payment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByRazorpayOrderId(String razorpayOrderId);

    Optional<Payment> findByRazorpayPaymentId(String razorpayPaymentId);

    List<Payment> findByMyProject_IdOrderByCreatedAtDesc(Long myProjectId);
}