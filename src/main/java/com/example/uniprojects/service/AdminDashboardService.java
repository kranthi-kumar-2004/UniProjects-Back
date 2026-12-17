package com.example.uniprojects.service;

import com.example.uniprojects.dto.AdminDashboardResponse;
import com.example.uniprojects.entity.*;
import com.example.uniprojects.enums.*;

import com.example.uniprojects.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminDashboardService {

    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final MyProjectRepository myProjectRepository;
    private final PaymentRepository paymentRepository;

    @Transactional(readOnly = true)
    public AdminDashboardResponse getDashboardOverview() {

        // Fetch records
        List<User> users = userRepository.findAll();

        List<Project> projects = projectRepository.findAll();

        List<MyProject> purchases = myProjectRepository.findAll();

        List<Payment> payments = paymentRepository.findAll();

        // Students
        long totalStudents = users.stream()
                .filter(user -> user.getRole() == Role.STUDENT)
                .count();

        // Projects
        long totalProjects = projects.size();

        long availableProjects = projects.stream()
                .filter(Project::isAvailable)
                .count();

        // Purchases
        long totalPurchases = purchases.size();

        long activeProjects = purchases.stream()
                .filter(p -> p.getStatus() == MyProjectStatus.ACTIVE)
                .count();

        long completedProjects = purchases.stream()
                .filter(p -> p.getStatus() == MyProjectStatus.COMPLETED)
                .count();

        long pendingPurchases = purchases.stream()
                .filter(p -> p.getStatus() == MyProjectStatus.PAYMENT_PENDING)
                .count();

        // Payments
        long pendingPayments = payments.stream()
                .filter(p ->
                        p.getPaymentStatus() == PaymentStatus.CREATED ||
                        p.getPaymentStatus() == PaymentStatus.PENDING
                )
                .count();

        long successfulPayments = payments.stream()
                .filter(p ->
                        p.getPaymentStatus() == PaymentStatus.SUCCESS
                )
                .count();

        long failedPayments = payments.stream()
                .filter(p ->
                        p.getPaymentStatus() == PaymentStatus.FAILED
                )
                .count();

        // Revenue
        BigDecimal totalRevenue = payments.stream()
                .filter(p ->
                        p.getPaymentStatus() == PaymentStatus.SUCCESS
                )
                .map(Payment::getAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return AdminDashboardResponse.builder()
                .totalStudents(totalStudents)
                .totalProjects(totalProjects)
                .availableProjects(availableProjects)
                .totalPurchases(totalPurchases)
                .activeProjects(activeProjects)
                .completedProjects(completedProjects)
                .pendingPurchases(pendingPurchases)
                .pendingPayments(pendingPayments)
                .successfulPayments(successfulPayments)
                .failedPayments(failedPayments)
                .totalRevenue(totalRevenue)
                .build();
    }
}