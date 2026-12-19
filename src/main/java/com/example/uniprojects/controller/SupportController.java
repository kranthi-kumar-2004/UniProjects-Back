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
@RequestMapping("/api/support")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
public class SupportController {

    private final SupportService supportService;

    @PostMapping("/conversations")
    public ResponseEntity<SupportConversationResponse> create(
            Authentication authentication,
            @RequestBody SupportCreateRequest request
    ) {

        return ResponseEntity.status(HttpStatus.CREATED).body(
                supportService.createConversation(
                        authentication.getName(), request
                )
        );
    }

    @GetMapping("/conversations")
    public ResponseEntity<List<SupportConversationResponse>> getMine(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                supportService.getMyConversations(
                        authentication.getName()
                )
        );
    }

    @GetMapping("/conversations/{id}/messages")
    public ResponseEntity<List<SupportMessageResponse>> getMessages(
            @PathVariable Long id,
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                supportService.getStudentMessages(
                        id, authentication.getName()
                )
        );
    }

    @PostMapping("/conversations/{id}/messages")
    public ResponseEntity<SupportMessageResponse> sendMessage(
            @PathVariable Long id,
            Authentication authentication,
            @RequestBody SupportMessageRequest request
    ) {

        return ResponseEntity.status(HttpStatus.CREATED).body(
                supportService.sendStudentMessage(
                        id, authentication.getName(), request
                )
        );
    }
}