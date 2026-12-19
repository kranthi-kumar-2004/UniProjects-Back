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

    // Verify student workspace ownership
    private ProjectWorkspace getStudentWorkspace(
            Long workspaceId,
            String email) {

        User user = getUser(email);

        return workspaceRepository.findById(workspaceId)
                .filter(workspace ->
                        workspace.getMyProject() != null
                                && workspace.getMyProject().getUser() != null
                                && workspace.getMyProject()
                                        .getUser()
                                        .getId()
                                        .equals(user.getId())
                )
                .orElseThrow(() ->
                        new EntityNotFoundException("Workspace not found"));
    }


    // =====================================================
    // STUDENT - GET MY WORKSPACES
    // =====================================================

    @Transactional(readOnly = true)
    public List<MyProjectResponse> getStudentWorkspaces(String email) {

        User user = getUser(email);

        return workspaceRepository.findAll()
                .stream()
                .filter(workspace ->
                        workspace.getMyProject() != null
                                && workspace.getMyProject().getUser() != null
                                && workspace.getMyProject()
                                        .getUser()
                                        .getId()
                                        .equals(user.getId())
                )
                .map(this::mapToMyProjectResponse)
                .toList();
    }


    // =====================================================
    // ADMIN - GET ALL WORKSPACES
    // =====================================================

    @Transactional(readOnly = true)
    public List<MyProjectResponse> getAllWorkspaces() {

        return workspaceRepository.findAll()
                .stream()
                .filter(workspace ->
                        workspace.getMyProject() != null
                )
                .map(this::mapToMyProjectResponse)
                .toList();
    }


    // =====================================================
    // COMMON WORKSPACE RESPONSE MAPPER
    // =====================================================

    private MyProjectResponse mapToMyProjectResponse(
            ProjectWorkspace workspace) {

        MyProject myProject = workspace.getMyProject();

        if (myProject == null) {
            throw new EntityNotFoundException(
                    "Workspace has no associated project purchase"
            );
        }

        if (myProject.getProject() == null) {
            throw new EntityNotFoundException(
                    "Purchased project not found"
            );
        }

        if (workspace.getStatus() == null) {
            throw new IllegalStateException(
                    "Workspace status is missing for workspace ID: "
                            + workspace.getId()
            );
        }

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
                .workspaceStatus(workspace.getStatus().name())
                .expectedDeliveryDate(
                        myProject.getExpectedDeliveryDate()
                )
                .createdAt(workspace.getCreatedAt())
                .build();
    }


    // =====================================================
    // STUDENT - GET RESOURCES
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


    // =====================================================
    // ADMIN - GET RESOURCES
    // =====================================================

    @Transactional(readOnly = true)
    public List<WorkspaceResourceResponse> getAdminResources(
            Long workspaceId) {

        getWorkspace(workspaceId);

        return resourceRepository
                .findByWorkspace_IdOrderByCreatedAtDesc(workspaceId)
                .stream()
                .map(this::mapResource)
                .toList();
    }


    // =====================================================
    // ADMIN - ADD RESOURCE
    // =====================================================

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


    // =====================================================
    // RESOURCE RESPONSE MAPPER
    // =====================================================

    private WorkspaceResourceResponse mapResource(
            WorkspaceResource resource) {

        return WorkspaceResourceResponse.builder()
                .id(resource.getId())
                .title(resource.getTitle())
                .description(resource.getDescription())
                .resourceUrl(resource.getResourceUrl())
                .resourceType(resource.getResourceType())
                .uploadedBy(
                        resource.getUploadedBy() != null
                                ? resource.getUploadedBy().getFullName()
                                : null
                )
                .createdAt(resource.getCreatedAt())
                .build();
    }


    // =====================================================
    // STUDENT - GET MILESTONES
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


    // =====================================================
    // ADMIN - GET MILESTONES
    // =====================================================

    @Transactional(readOnly = true)
    public List<WorkspaceMilestoneResponse> getAdminMilestones(
            Long workspaceId) {

        getWorkspace(workspaceId);

        return milestoneRepository
                .findByWorkspace_IdOrderByCreatedAtAsc(workspaceId)
                .stream()
                .map(this::mapMilestone)
                .toList();
    }


    // =====================================================
    // ADMIN - ADD MILESTONE
    // =====================================================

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


    // =====================================================
    // ADMIN - UPDATE MILESTONE
    // =====================================================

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


    // =====================================================
    // MILESTONE RESPONSE MAPPER
    // =====================================================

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
    // GET MESSAGES - STUDENT / ADMIN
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


    // =====================================================
    // SEND MESSAGE - STUDENT / ADMIN
    // =====================================================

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


    // =====================================================
    // MESSAGE RESPONSE MAPPER
    // =====================================================

    private WorkspaceMessageResponse mapMessage(
            WorkspaceMessage message) {

        return WorkspaceMessageResponse.builder()
                .id(message.getId())
                .senderName(
                        message.getSender() != null
                                ? message.getSender().getFullName()
                                : null
                )
                .senderRole(
                        message.getSender() != null
                                && message.getSender().getRole() != null
                                ? message.getSender().getRole().name()
                                : null
                )
                .message(message.getMessage())
                .read(message.isRead())
                .createdAt(message.getCreatedAt())
                .build();
    }

}