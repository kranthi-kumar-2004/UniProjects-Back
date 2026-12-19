
package com.example.uniprojects.service;

import com.example.uniprojects.dto.MyProjectResponse;
import com.example.uniprojects.entity.*;
import com.example.uniprojects.enums.MyProjectStatus;
import com.example.uniprojects.enums.PaymentStatus;
import com.example.uniprojects.enums.WorkspaceStatus;
import com.example.uniprojects.repository.*;

import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PurchaseService {

    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final MyProjectRepository myProjectRepository;
    private final PaymentRepository paymentRepository;
    private final ProjectWorkspaceRepository workspaceRepository;

    // NEW: Referral service
    private final ReferralService referralService;

    /*
     * TEMPORARY PAYMENT SYSTEM
     *
     * Payment is automatically marked SUCCESS.
     * Razorpay will be integrated later.
     */

    @Transactional
    public MyProjectResponse purchaseProject(
            Long projectId,
            String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new EntityNotFoundException("User not found"));

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Project not found"));

        if (!project.isAvailable()) {
            throw new IllegalStateException(
                    "This project is currently unavailable");
        }

        BigDecimal price = project.getPrice();

        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException("Invalid project price");
        }

        LocalDateTime now = LocalDateTime.now();

        // 1. Create My Project
        MyProject myProject = MyProject.builder()
                .user(user)
                .project(project)
                .purchasePrice(price)
                .status(MyProjectStatus.ACTIVE)
                .startedAt(now)
                .expectedDeliveryDate(
                        project.getExpectedDeliveryDays() == null
                                ? null
                                : now.plusDays(
                                        project.getExpectedDeliveryDays())
                )
                .build();

        myProject = myProjectRepository.save(myProject);

        // 2. Create successful payment record
        Payment payment = Payment.builder()
                .myProject(myProject)
                .user(user)
                .gateway("TEST")
                .razorpayOrderId(
                        "TEST-" + UUID.randomUUID()
                )
                .amount(price)
                .currency("INR")
                .paymentStatus(PaymentStatus.SUCCESS)
                .paidAt(now)
                .build();

        Payment savedPayment = paymentRepository.save(payment);

        // 3. Generate referral cashback
        // Only if the purchasing student was referred by someone.
        referralService.createRewardForPurchase(
                user,
                myProject,
                savedPayment
        );

        // 4. Create active workspace
        ProjectWorkspace workspace = ProjectWorkspace.builder()
                .myProject(myProject)
                .title(project.getProjectTitle())
                .description(project.getShortDescription())
                .status(WorkspaceStatus.ACTIVE)
                .build();

        workspaceRepository.save(workspace);

        // 5. Return purchase response
        return mapToResponse(myProject, workspace);
    }

    // Get all purchased projects
    @Transactional(readOnly = true)
    public List<MyProjectResponse> getMyProjects(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new EntityNotFoundException("User not found"));

        return myProjectRepository
                .findByUser_IdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(myProject -> {

                    ProjectWorkspace workspace =
                            workspaceRepository
                                    .findByMyProject_Id(myProject.getId())
                                    .orElse(null);

                    return mapToResponse(myProject, workspace);
                })
                .toList();
    }

    // Get individual purchased project
    @Transactional(readOnly = true)
    public MyProjectResponse getMyProject(
            Long myProjectId,
            String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new EntityNotFoundException("User not found"));

        MyProject myProject = myProjectRepository
                .findByIdAndUser_Id(myProjectId, user.getId())
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Purchased project not found"));

        ProjectWorkspace workspace = workspaceRepository
                .findByMyProject_Id(myProjectId)
                .orElse(null);

        return mapToResponse(myProject, workspace);
    }

    // Convert entity to response
    private MyProjectResponse mapToResponse(
            MyProject myProject,
            ProjectWorkspace workspace) {

        return MyProjectResponse.builder()
                .id(myProject.getId())
                .projectId(myProject.getProject().getId())
                .projectTitle(
                        myProject.getProject().getProjectTitle())
                .thumbnailUrl(
                        myProject.getProject().getThumbnailUrl())
                .purchasePrice(myProject.getPurchasePrice())
                .status(myProject.getStatus())
                .workspaceId(
                        workspace == null ? null : workspace.getId())
                .workspaceStatus(
                        workspace == null
                                ? WorkspaceStatus.LOCKED.name()
                                : workspace.getStatus().name())
                .expectedDeliveryDate(
                        myProject.getExpectedDeliveryDate())
                .createdAt(myProject.getCreatedAt())
                .build();
    }
}
