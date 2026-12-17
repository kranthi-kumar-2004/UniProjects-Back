package com.example.uniprojects.controller;

import com.example.uniprojects.dto.ForgotPasswordRequest;
import com.example.uniprojects.dto.VerifyOtpRequest;
import com.example.uniprojects.dto.ResetPasswordRequest;
import com.example.uniprojects.service.PasswordResetService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    public PasswordResetController(
            PasswordResetService passwordResetService
    ) {
        this.passwordResetService = passwordResetService;
    }

    // STEP 1: Forgot Password - Send OTP

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request
    ) {

        boolean userExists =
                passwordResetService.sendOtp(request.email());

        if (!userExists) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of(
                            "message",
                            "User not found. Please use a different account."
                    )
            );
        }

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "OTP sent successfully. Please check your email."
                )
        );
    }

    // STEP 2: Verify OTP

    @PostMapping("/verify-reset-otp")
    public ResponseEntity<?> verifyOtp(
            @Valid @RequestBody VerifyOtpRequest request
    ) {

        passwordResetService.verifyOtp(
                request.email(),
                request.otp()
        );

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "OTP verified successfully."
                )
        );
    }

    // STEP 3: Reset Password

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request
    ) {

        passwordResetService.resetPassword(
                request.email(),
                request.otp(),
                request.newPassword(),
                request.confirmPassword()
        );

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "Password changed successfully."
                )
        );
    }
}