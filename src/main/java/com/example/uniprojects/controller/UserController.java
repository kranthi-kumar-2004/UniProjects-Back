package com.example.uniprojects.controller;

import com.example.uniprojects.dto.UpdateUserProfileRequest;
import com.example.uniprojects.dto.UserProfileResponse;
import com.example.uniprojects.entity.User;
import com.example.uniprojects.repository.UserRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.CONFLICT;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // GET LOGGED-IN USER PROFILE
    @GetMapping("/profile")
    @Transactional(readOnly = true)
    public ResponseEntity<UserProfileResponse> getMyProfile(
            Authentication authentication) {

        User user = getAuthenticatedUser(authentication);

        return ResponseEntity.ok(toProfileResponse(user));
    }

    // UPDATE LOGGED-IN USER PROFILE
    @PutMapping("/profile")
    @Transactional
    public ResponseEntity<UserProfileResponse> updateMyProfile(
            Authentication authentication,
            @RequestBody UpdateUserProfileRequest request) {

        if (request == null) {
            throw new ResponseStatusException(
                    BAD_REQUEST, "Request body is required"
            );
        }

        // Validate full name
        if (request.fullName() == null
                || request.fullName().isBlank()) {

            throw new ResponseStatusException(
                    BAD_REQUEST, "Full name is required"
            );
        }

        // Validate field lengths
        if (request.fullName().trim().length() > 100
                || (request.collegeName() != null
                && request.collegeName().trim().length() > 200)
                || (request.branch() != null
                && request.branch().trim().length() > 100)) {

            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "One or more fields exceed the allowed length"
            );
        }

        // Validate mobile number
        if (request.mobileNumber() == null
                || !request.mobileNumber().trim()
                .matches("^[6-9][0-9]{9}$")) {

            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "Enter a valid 10-digit Indian mobile number"
            );
        }

        User user = getAuthenticatedUser(authentication);

        String newMobileNumber = request.mobileNumber().trim();

        // Check whether mobile number belongs to another user
        if (userRepository.existsByMobileNumberAndIdNot(
                newMobileNumber, user.getId())) {

            throw new ResponseStatusException(
                    CONFLICT,
                    "This mobile number is already registered"
            );
        }

        // Update profile fields
        user.setFullName(request.fullName().trim());

        user.setCollegeName(
                request.collegeName() == null
                        ? ""
                        : request.collegeName().trim()
        );

        user.setBranch(
                request.branch() == null
                        ? ""
                        : request.branch().trim()
        );

        user.setMobileNumber(newMobileNumber);

        User savedUser = userRepository.save(user);

        return ResponseEntity.ok(toProfileResponse(savedUser));
    }

    // FIND CURRENT USER USING JWT AUTHENTICATION
    private User getAuthenticatedUser(Authentication authentication) {

        if (authentication == null
                || authentication.getName() == null
                || authentication.getName().isBlank()) {

            throw new ResponseStatusException(
                    NOT_FOUND, "Authenticated user not found"
            );
        }

        return userRepository.findByEmail(authentication.getName())
                .filter(User::isActive)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                NOT_FOUND, "User profile not found"
                        )
                );
    }

    // CONVERT ENTITY TO RESPONSE DTO
    private UserProfileResponse toProfileResponse(User user) {

        return new UserProfileResponse(
                user.getId(),
                user.getFullName(),
                user.getCollegeName(),
                user.getBranch(),
                user.getEmail(),
                user.getRole().name(),
                user.getReferralCode(),
                user.getMobileNumber()
        );
    }
}