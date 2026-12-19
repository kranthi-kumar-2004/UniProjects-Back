package com.example.uniprojects.service;

import com.example.uniprojects.dto.*;
import com.example.uniprojects.entity.*;
import com.example.uniprojects.enums.Role;
import com.example.uniprojects.enums.SupportStatus;
import com.example.uniprojects.repository.*;

import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SupportService {

    private final UserRepository userRepository;
    private final SupportConversationRepository conversationRepository;
    private final SupportMessageRepository messageRepository;

    // STUDENT CREATES CONVERSATION

    @Transactional
    public SupportConversationResponse createConversation(
            String email,
            SupportCreateRequest request
    ) {

        if (request == null
                || request.subject() == null
                || request.subject().isBlank()
                || request.message() == null
                || request.message().isBlank()) {

            throw new IllegalArgumentException(
                    "Subject and message are required"
            );
        }

        if (request.subject().trim().length() > 150
                || request.message().trim().length() > 5000) {

            throw new IllegalArgumentException(
                    "Subject or message exceeds the allowed length"
            );
        }

        User student = getUser(email);

        if (student.getRole() != Role.STUDENT) {
            throw new IllegalStateException(
                    "Only students can create support conversations"
            );
        }

        SupportConversation conversation =
                SupportConversation.builder()
                        .student(student)
                        .subject(request.subject().trim())
                        .status(SupportStatus.OPEN)
                        .build();

        conversation = conversationRepository.save(conversation);

        saveMessage(conversation, student, request.message().trim());

        return mapConversation(conversation);
    }

    // STUDENT CONVERSATIONS

    @Transactional(readOnly = true)
    public List<SupportConversationResponse> getMyConversations(
            String email
    ) {

        User student = getUser(email);

        return conversationRepository
                .findByStudent_IdOrderByLastMessageAtDesc(student.getId())
                .stream()
                .map(this::mapConversation)
                .toList();
    }

    // STUDENT GETS MESSAGES

    @Transactional
    public List<SupportMessageResponse> getStudentMessages(
            Long conversationId,
            String email
    ) {

        User student = getUser(email);

        SupportConversation conversation =
                getStudentConversation(conversationId, student.getId());

        messageRepository.markMessagesAsRead(
                conversationId,
                Role.ADMIN.name()
        );

        return getMessages(conversationId);
    }

    // ADMIN GETS MESSAGES

    @Transactional
    public List<SupportMessageResponse> getAdminMessages(
            Long conversationId
    ) {

        getConversation(conversationId);

        messageRepository.markMessagesAsRead(
                conversationId,
                Role.STUDENT.name()
        );

        return getMessages(conversationId);
    }

    // STUDENT SENDS MESSAGE

    @Transactional
    public SupportMessageResponse sendStudentMessage(
            Long conversationId,
            String email,
            SupportMessageRequest request
    ) {

        User student = getUser(email);

        SupportConversation conversation =
                getStudentConversation(conversationId, student.getId());

        validateMessage(request);

        if (conversation.getStatus() == SupportStatus.CLOSED) {
            throw new IllegalStateException(
                    "This conversation is closed. Reopen it before sending a message."
            );
        }

        SupportMessage message = saveMessage(
                conversation,
                student,
                request.message().trim()
        );

        return mapMessage(message);
    }

    // ADMIN SENDS MESSAGE

    @Transactional
    public SupportMessageResponse sendAdminMessage(
            Long conversationId,
            String email,
            SupportMessageRequest request
    ) {

        User admin = getUser(email);

        SupportConversation conversation =
                getConversation(conversationId);

        validateMessage(request);

        if (conversation.getStatus() == SupportStatus.CLOSED) {
            throw new IllegalStateException(
                    "This conversation is closed"
            );
        }

        SupportMessage message = saveMessage(
                conversation,
                admin,
                request.message().trim()
        );

        return mapMessage(message);
    }

    // ADMIN GETS ALL CONVERSATIONS

    @Transactional(readOnly = true)
    public List<SupportConversationResponse> getAllConversations() {

        return conversationRepository
                .findAllByOrderByLastMessageAtDesc()
                .stream()
                .map(this::mapConversation)
                .toList();
    }

    // CHANGE STATUS

    @Transactional
    public SupportConversationResponse updateStatus(
            Long conversationId,
            SupportStatusRequest request
    ) {

        if (request == null || request.status() == null) {
            throw new IllegalArgumentException(
                    "Conversation status is required"
            );
        }

        SupportConversation conversation =
                getConversation(conversationId);

        conversation.setStatus(request.status());

        return mapConversation(
                conversationRepository.save(conversation)
        );
    }

    // HELPER METHODS

    private User getUser(String email) {

        return userRepository.findByEmail(email)
                .filter(User::isActive)
                .orElseThrow(() ->
                        new EntityNotFoundException("User not found")
                );
    }

    private SupportConversation getConversation(Long id) {

        return conversationRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Support conversation not found"
                        )
                );
    }

    private SupportConversation getStudentConversation(
            Long conversationId,
            Long studentId
    ) {

        return conversationRepository
                .findByIdAndStudent_Id(conversationId, studentId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Support conversation not found"
                        )
                );
    }

    private void validateMessage(SupportMessageRequest request) {

        if (request == null
                || request.message() == null
                || request.message().isBlank()) {

            throw new IllegalArgumentException(
                    "Message cannot be empty"
            );
        }

        if (request.message().trim().length() > 5000) {
            throw new IllegalArgumentException(
                    "Message cannot exceed 5000 characters"
            );
        }
    }

    private SupportMessage saveMessage(
            SupportConversation conversation,
            User sender,
            String content
    ) {

        SupportMessage message = SupportMessage.builder()
                .conversation(conversation)
                .sender(sender)
                .senderRole(sender.getRole().name())
                .message(content)
                .read(false)
                .build();

        message = messageRepository.save(message);

        conversation.setLastMessageAt(message.getCreatedAt());

        conversationRepository.save(conversation);

        return message;
    }

    private List<SupportMessageResponse> getMessages(Long id) {

        return messageRepository
                .findByConversation_IdOrderByCreatedAtAsc(id)
                .stream()
                .map(this::mapMessage)
                .toList();
    }

    private SupportMessageResponse mapMessage(
            SupportMessage message
    ) {

        return new SupportMessageResponse(
                message.getId(),
                message.getSender().getId(),
                message.getSender().getFullName(),
                message.getSenderRole(),
                message.getMessage(),
                message.isRead(),
                message.getCreatedAt()
        );
    }

    private SupportConversationResponse mapConversation(
            SupportConversation conversation
    ) {

        long unreadCount = messageRepository
                .countByConversation_IdAndSenderRoleAndReadFalse(
                        conversation.getId(),
                        Role.STUDENT.name()
                );

        String lastMessage = messageRepository
                .findTopByConversation_IdOrderByCreatedAtDesc(
                        conversation.getId()
                )
                .map(SupportMessage::getMessage)
                .orElse("");

        return new SupportConversationResponse(
                conversation.getId(),
                conversation.getStudent().getId(),
                conversation.getStudent().getFullName(),
                conversation.getStudent().getEmail(),
                conversation.getSubject(),
                conversation.getStatus(),
                unreadCount,
                lastMessage,
                conversation.getCreatedAt(),
                conversation.getLastMessageAt()
        );
    }
}