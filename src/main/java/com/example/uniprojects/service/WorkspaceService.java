package com.example.uniprojects.service;

import com.example.uniprojects.dto.*;
import com.example.uniprojects.entity.*;
import com.example.uniprojects.repository.*;

import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkspaceService {

    private final UserRepository userRepository;
    private final ProjectWorkspaceRepository workspaceRepository;
    private final WorkspaceResourceRepository resourceRepository;
    private final WorkspaceMilestoneRepository milestoneRepository;
    private final WorkspaceMessageRepository messageRepository;

    // =====================================================
    // COMMON METHODS
    // =====================================================

    private User getUser(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new EntityNotFoundException("User not found"));
    }

    private ProjectWorkspace getWorkspace(Long workspaceId) {

        return workspaceRepository.findById(workspaceId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Workspace not found"));
    }

    // Find workspace and verify student ownership
    private ProjectWorkspace getStudentWorkspace(
            Long workspaceId,
            String email) {

        User user = getUser(email);

        return workspaceRepository.findById(workspaceId)
                .filter(workspace ->
                        workspace.getMyProject()
                                .getUser()
                                .getId()
                                .equals(user.getId())
                )
                .orElseThrow(() ->
                        new EntityNotFoundException("Workspace not found"));
    }

    // =====================================================
    // STUDENT WORKSPACES
    // =====================================================

    @Transactional(readOnly = true)
    public List<MyProjectResponse> getStudentWorkspaces(String email) {

        User user = getUser(email);

        return workspaceRepository.findAll()
                .stream()
                .filter(workspace ->
                        workspace.getMyProject()
                                .getUser()
                                .getId()
                                .equals(user.getId())
                )
                .map(workspace -> {

                    MyProject myProject = workspace.getMyProject();

                    return MyProjectResponse.builder()
                            .id(myProject.getId())
                            .projectId(myProject.getProject().getId())
                            .projectTitle(workspace.getTitle())
                            .thumbnailUrl(
                                    myProject.getProject().getThumbnailUrl()
                            )
                            .purchasePrice(myProject.getPurchasePrice())
                            .status(myProject.getStatus())
                            .workspaceId(workspace.getId())
                            .workspaceStatus(
                                    workspace.getStatus().name()
                            )
                            .expectedDeliveryDate(
                                    myProject.getExpectedDeliveryDate()
                            )
                            .createdAt(workspace.getCreatedAt())
                            .build();
                })
                .toList();
    }

    // =====================================================
    // RESOURCES
    // =====================================================

    @Transactional(readOnly = true)
    public List<WorkspaceResourceResponse> getResources(
            Long workspaceId,
            String email) {

        getStudentWorkspace(workspaceId, email);

        return resourceRepository
                .findByWorkspace_IdOrderByCreatedAtDesc(workspaceId)
                .stream()
                .map(this::mapResource)
                .toList();
    }

    @Transactional
    public WorkspaceResourceResponse addResource(
            Long workspaceId,
            WorkspaceResourceRequest request,
            String email) {

        ProjectWorkspace workspace = getWorkspace(workspaceId);

        User admin = getUser(email);

        WorkspaceResource resource = WorkspaceResource.builder()
                .workspace(workspace)
                .title(request.getTitle())
                .description(request.getDescription())
                .resourceUrl(request.getResourceUrl())
                .resourceType(request.getResourceType())
                .uploadedBy(admin)
                .build();

        return mapResource(resourceRepository.save(resource));
    }

    private WorkspaceResourceResponse mapResource(
            WorkspaceResource resource) {

        return WorkspaceResourceResponse.builder()
                .id(resource.getId())
                .title(resource.getTitle())
                .description(resource.getDescription())
                .resourceUrl(resource.getResourceUrl())
                .resourceType(resource.getResourceType())
                .uploadedBy(resource.getUploadedBy().getFullName())
                .createdAt(resource.getCreatedAt())
                .build();
    }

    // =====================================================
    // MILESTONES
    // =====================================================

    @Transactional(readOnly = true)
    public List<WorkspaceMilestoneResponse> getMilestones(
            Long workspaceId,
            String email) {

        getStudentWorkspace(workspaceId, email);

        return milestoneRepository
                .findByWorkspace_IdOrderByCreatedAtAsc(workspaceId)
                .stream()
                .map(this::mapMilestone)
                .toList();
    }

    @Transactional
    public WorkspaceMilestoneResponse addMilestone(
            Long workspaceId,
            WorkspaceMilestoneRequest request) {

        ProjectWorkspace workspace = getWorkspace(workspaceId);

        WorkspaceMilestone milestone = WorkspaceMilestone.builder()
                .workspace(workspace)
                .title(request.getTitle())
                .description(request.getDescription())
                .dueDate(request.getDueDate())
                .completed(false)
                .build();

        return mapMilestone(milestoneRepository.save(milestone));
    }

    @Transactional
    public WorkspaceMilestoneResponse updateMilestone(
            Long milestoneId,
            boolean completed) {

        WorkspaceMilestone milestone =
                milestoneRepository.findById(milestoneId)
                        .orElseThrow(() ->
                                new EntityNotFoundException(
                                        "Milestone not found"
                                ));

        milestone.setCompleted(completed);

        milestone.setCompletedAt(
                completed ? LocalDateTime.now() : null
        );

        return mapMilestone(milestoneRepository.save(milestone));
    }

    private WorkspaceMilestoneResponse mapMilestone(
            WorkspaceMilestone milestone) {

        return WorkspaceMilestoneResponse.builder()
                .id(milestone.getId())
                .title(milestone.getTitle())
                .description(milestone.getDescription())
                .dueDate(milestone.getDueDate())
                .completed(milestone.isCompleted())
                .completedAt(milestone.getCompletedAt())
                .createdAt(milestone.getCreatedAt())
                .build();
    }

    // =====================================================
    // MESSAGES
    // =====================================================

    @Transactional(readOnly = true)
    public List<WorkspaceMessageResponse> getMessages(
            Long workspaceId,
            String email,
            boolean admin) {

        if (admin) {
            getWorkspace(workspaceId);
        } else {
            getStudentWorkspace(workspaceId, email);
        }

        return messageRepository
                .findByWorkspace_IdOrderByCreatedAtAsc(workspaceId)
                .stream()
                .map(this::mapMessage)
                .toList();
    }

    @Transactional
    public WorkspaceMessageResponse sendMessage(
            Long workspaceId,
            WorkspaceMessageRequest request,
            String email,
            boolean admin) {

        ProjectWorkspace workspace = admin
                ? getWorkspace(workspaceId)
                : getStudentWorkspace(workspaceId, email);

        User sender = getUser(email);

        WorkspaceMessage message = WorkspaceMessage.builder()
                .workspace(workspace)
                .sender(sender)
                .message(request.getMessage())
                .read(false)
                .build();

        return mapMessage(messageRepository.save(message));
    }

    private WorkspaceMessageResponse mapMessage(
            WorkspaceMessage message) {

        return WorkspaceMessageResponse.builder()
                .id(message.getId())
                .senderName(message.getSender().getFullName())
                .senderRole(message.getSender().getRole().name())
                .message(message.getMessage())
                .read(message.isRead())
                .createdAt(message.getCreatedAt())
                .build();
    }
}