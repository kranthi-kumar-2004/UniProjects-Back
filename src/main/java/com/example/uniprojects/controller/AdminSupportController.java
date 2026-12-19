package com.example.uniprojects.controller;

import com.example.uniprojects.dto.*;
import com.example.uniprojects.service.SupportService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/support/conversations")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminSupportController {

    private final SupportService supportService;

    @GetMapping
    public ResponseEntity<List<SupportConversationResponse>> getAll() {

        return ResponseEntity.ok(
                supportService.getAllConversations()
        );
    }

    @GetMapping("/{id}/messages")
    public ResponseEntity<List<SupportMessageResponse>> getMessages(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                supportService.getAdminMessages(id)
        );
    }

    @PostMapping("/{id}/messages")
    public ResponseEntity<SupportMessageResponse> sendMessage(
            @PathVariable Long id,
            Authentication authentication,
            @RequestBody SupportMessageRequest request
    ) {

        return ResponseEntity.status(HttpStatus.CREATED).body(
                supportService.sendAdminMessage(
                        id, authentication.getName(), request
                )
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<SupportConversationResponse> updateStatus(
            @PathVariable Long id,
            @RequestBody SupportStatusRequest request
    ) {

        return ResponseEntity.ok(
                supportService.updateStatus(id, request)
        );
    }
}