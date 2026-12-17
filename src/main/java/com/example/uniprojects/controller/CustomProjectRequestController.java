package com.example.uniprojects.controller;

import com.example.uniprojects.dto.CustomProjectRequestDto;
import com.example.uniprojects.dto.CustomProjectQuoteDto;
import com.example.uniprojects.dto.CustomProjectRequestResponse;

import com.example.uniprojects.service.CustomProjectRequestService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/custom-requests")
@RequiredArgsConstructor
public class CustomProjectRequestController {

    private final CustomProjectRequestService requestService;

    // STUDENT: Submit request
    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<CustomProjectRequestResponse> submitRequest(
            @Valid @RequestBody CustomProjectRequestDto dto,
            Authentication authentication) {

        CustomProjectRequestResponse response =
                requestService.submitRequest(
                        authentication.getName(),
                        dto
                );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // STUDENT: Get own requests
    @GetMapping("/my-requests")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<CustomProjectRequestResponse>> getMyRequests(
            Authentication authentication) {

        return ResponseEntity.ok(
                requestService.getMyRequests(authentication.getName())
        );
    }

    // STUDENT: Get own request by ID
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<CustomProjectRequestResponse> getMyRequest(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
                requestService.getMyRequest(id, authentication.getName())
        );
    }

    // ADMIN: Get all requests
    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<CustomProjectRequestResponse>> getAllRequests() {

        return ResponseEntity.ok(requestService.getAllRequests());
    }

    // ADMIN: Mark request under review
    @PatchMapping("/admin/{id}/review")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CustomProjectRequestResponse> markUnderReview(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                requestService.markUnderReview(id)
        );
    }

    // ADMIN: Provide quotation
    @PatchMapping("/admin/{id}/quote")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CustomProjectRequestResponse> provideQuote(
            @PathVariable Long id,
            @Valid @RequestBody CustomProjectQuoteDto dto) {

        return ResponseEntity.ok(
                requestService.provideQuote(id, dto)
        );
    }

    // STUDENT: Accept quotation
    @PatchMapping("/{id}/accept")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<CustomProjectRequestResponse> acceptQuote(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
                requestService.acceptQuote(
                        id,
                        authentication.getName()
                )
        );
    }

    // ADMIN: Reject request
    @PatchMapping("/admin/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CustomProjectRequestResponse> rejectRequest(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body) {

        String remarks = body == null ? null : body.get("remarks");

        return ResponseEntity.ok(
                requestService.rejectRequest(id, remarks)
        );
    }
}