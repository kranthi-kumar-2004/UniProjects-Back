
package com.example.uniprojects.controller;

import com.example.uniprojects.dto.AuthResponse;
import com.example.uniprojects.dto.LoginRequest;
import com.example.uniprojects.dto.ReferralPreviewResponse;
import com.example.uniprojects.dto.RegisterRequest;
import com.example.uniprojects.service.AuthService;
import com.example.uniprojects.service.ReferralService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.uniprojects.dto.GoogleLoginRequest;
import com.example.uniprojects.dto.GoogleProfileResponse;
import com.example.uniprojects.dto.GoogleRegisterRequest;
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final ReferralService referralService;

    public AuthController(
            AuthService authService,
            ReferralService referralService
    ) {
        this.authService = authService;
        this.referralService = referralService;
    }

    // Student Registration
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        AuthResponse response = authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Student Login
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse response = authService.login(request);

        return ResponseEntity.ok(response);
    }

    // Verify Referral Code
    @GetMapping("/referral/{code}")
    public ResponseEntity<ReferralPreviewResponse> verifyReferral(
            @PathVariable String code
    ) {
        return ResponseEntity.ok(
                referralService.verifyReferralCode(code)
        );
    }
    @PostMapping("/google/register")
public ResponseEntity<AuthResponse> googleRegister(
        @Valid @RequestBody GoogleRegisterRequest request) {

    AuthResponse response = authService.googleRegister(request);

    return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(response);
}

@PostMapping("/google/login")
public ResponseEntity<AuthResponse> googleLogin(
        @Valid @RequestBody GoogleLoginRequest request) {

    AuthResponse response = authService.googleLogin(request);

    return ResponseEntity.ok(response);
}
@PostMapping("/google/profile")
public ResponseEntity<GoogleProfileResponse> googleProfile(
        @Valid @RequestBody GoogleLoginRequest request
) {

    GoogleProfileResponse response =
            authService.getGoogleProfile(request);

    return ResponseEntity.ok(response);
}

}
