package com.example.uniprojects.service;

import com.example.uniprojects.dto.CustomProjectRequestDto;
import com.example.uniprojects.dto.CustomProjectQuoteDto;
import com.example.uniprojects.dto.CustomProjectRequestResponse;

import com.example.uniprojects.entity.CustomProjectRequest;
import com.example.uniprojects.entity.User;

import com.example.uniprojects.enums.CustomRequestStatus;

import com.example.uniprojects.repository.CustomProjectRequestRepository;
import com.example.uniprojects.repository.UserRepository;

import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomProjectRequestService {

    private final CustomProjectRequestRepository requestRepository;
    private final UserRepository userRepository;

    // STUDENT: Submit custom project request
    @Transactional
    public CustomProjectRequestResponse submitRequest(
            String email,
            CustomProjectRequestDto dto) {

        User user = getUserByEmail(email);

        CustomProjectRequest request = CustomProjectRequest.builder()
                .user(user)
                .projectTitle(dto.getProjectTitle())
                .projectDescription(dto.getProjectDescription())
                .requiredTechnologies(
                        dto.getRequiredTechnologies() == null
                                ? List.of()
                                : dto.getRequiredTechnologies()
                )
                .referenceUrl(dto.getReferenceUrl())
                .proposedBudget(dto.getProposedBudget())
                .status(CustomRequestStatus.SUBMITTED)
                .build();

        CustomProjectRequest saved = requestRepository.save(request);

        return mapToResponse(saved);
    }

    // STUDENT: Get all own requests
    @Transactional(readOnly = true)
    public List<CustomProjectRequestResponse> getMyRequests(String email) {

        User user = getUserByEmail(email);

        return requestRepository
                .findByUser_IdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // STUDENT: Get a particular own request
    @Transactional(readOnly = true)
    public CustomProjectRequestResponse getMyRequest(
            Long requestId,
            String email) {

        User user = getUserByEmail(email);

        CustomProjectRequest request = requestRepository
                .findByIdAndUser_Id(requestId, user.getId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Custom request not found"));

        return mapToResponse(request);
    }

    // ADMIN: Get all requests
    @Transactional(readOnly = true)
    public List<CustomProjectRequestResponse> getAllRequests() {

        return requestRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ADMIN: Provide quotation
    @Transactional
    public CustomProjectRequestResponse provideQuote(
            Long requestId,
            CustomProjectQuoteDto dto) {

        CustomProjectRequest request = getRequest(requestId);

        if (request.getStatus() != CustomRequestStatus.SUBMITTED
                && request.getStatus() != CustomRequestStatus.UNDER_REVIEW) {

            throw new IllegalStateException(
                    "Quotation cannot be provided for this request status"
            );
        }

        request.setQuotedPrice(dto.getQuotedPrice());
        request.setExpectedDeliveryDays(dto.getExpectedDeliveryDays());
        request.setAdminRemarks(dto.getAdminRemarks());
        request.setStatus(CustomRequestStatus.QUOTED);

        return mapToResponse(requestRepository.save(request));
    }

    // ADMIN: Mark request as under review
    @Transactional
    public CustomProjectRequestResponse markUnderReview(Long requestId) {

        CustomProjectRequest request = getRequest(requestId);

        if (request.getStatus() != CustomRequestStatus.SUBMITTED) {
            throw new IllegalStateException(
                    "Only submitted requests can be moved to review"
            );
        }

        request.setStatus(CustomRequestStatus.UNDER_REVIEW);

        return mapToResponse(requestRepository.save(request));
    }

    // STUDENT: Accept quotation
    @Transactional
    public CustomProjectRequestResponse acceptQuote(
            Long requestId,
            String email) {

        User user = getUserByEmail(email);

        CustomProjectRequest request = requestRepository
                .findByIdAndUser_Id(requestId, user.getId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Custom request not found"));

        if (request.getStatus() != CustomRequestStatus.QUOTED) {
            throw new IllegalStateException(
                    "Only quoted requests can be accepted"
            );
        }

        request.setStatus(CustomRequestStatus.ACCEPTED);

        return mapToResponse(requestRepository.save(request));
    }

    // ADMIN: Reject request
    @Transactional
    public CustomProjectRequestResponse rejectRequest(
            Long requestId,
            String remarks) {

        CustomProjectRequest request = getRequest(requestId);

        if (request.getStatus() == CustomRequestStatus.ACCEPTED
                || request.getStatus() == CustomRequestStatus.CONVERTED_TO_PROJECT
                || request.getStatus() == CustomRequestStatus.REJECTED) {

            throw new IllegalStateException(
                    "This request cannot be rejected"
            );
        }

        request.setStatus(CustomRequestStatus.REJECTED);
        request.setAdminRemarks(remarks);

        return mapToResponse(requestRepository.save(request));
    }

    // Find request
    private CustomProjectRequest getRequest(Long requestId) {

        return requestRepository.findById(requestId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Custom request not found"));
    }

    // Find user using authenticated email
    private User getUserByEmail(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new EntityNotFoundException("User not found"));
    }

    // Entity to DTO
    private CustomProjectRequestResponse mapToResponse(
            CustomProjectRequest request) {

        return CustomProjectRequestResponse.builder()
                .id(request.getId())
                .userId(request.getUser().getId())
                .studentName(request.getUser().getFullName())
                .projectTitle(request.getProjectTitle())
                .projectDescription(request.getProjectDescription())
                .requiredTechnologies(request.getRequiredTechnologies())
                .referenceUrl(request.getReferenceUrl())
                .proposedBudget(request.getProposedBudget())
                .quotedPrice(request.getQuotedPrice())
                .expectedDeliveryDays(request.getExpectedDeliveryDays())
                .status(request.getStatus())
                .adminRemarks(request.getAdminRemarks())
                .createdAt(request.getCreatedAt())
                .updatedAt(request.getUpdatedAt())
                .build();
    }
}