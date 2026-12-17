package com.example.uniprojects.service;

import com.example.uniprojects.dto.AuthResponse;
import com.example.uniprojects.dto.LoginRequest;
import com.example.uniprojects.dto.RegisterRequest;
import com.example.uniprojects.dto.GoogleLoginRequest;
import com.example.uniprojects.dto.GoogleProfileResponse;
import com.example.uniprojects.dto.GoogleRegisterRequest;
import com.example.uniprojects.entity.User;
import com.example.uniprojects.enums.Role;
import com.example.uniprojects.repository.UserRepository;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Collections;
import java.util.Locale;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final GoogleIdTokenVerifier googleVerifier;

    private final SecureRandom secureRandom = new SecureRandom();

    private static final String CHARACTERS =
            "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            @Value("${google.client-id}") String googleClientId) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;

        this.googleVerifier = new GoogleIdTokenVerifier.Builder(
                new NetHttpTransport(),
                GsonFactory.getDefaultInstance()
        )
                .setAudience(Collections.singletonList(googleClientId))
                .build();
    }

    // --------------------------------------------------
    // NORMAL STUDENT REGISTRATION
    // --------------------------------------------------

    @Transactional
    public AuthResponse register(RegisterRequest request) {

        String email = request.email().trim().toLowerCase(Locale.ROOT);
        String mobile = request.mobileNumber().trim();

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already registered");
        }

        if (userRepository.existsByMobileNumber(mobile)) {
            throw new IllegalArgumentException("Mobile number already registered");
        }

        User referrer = validateReferralCode(request.referralCode());

        User user = User.builder()
                .fullName(request.fullName().trim())
                .collegeName(request.collegeName().trim())
                .email(email)
                .branch(request.branch().trim())
                .mobileNumber(mobile)
                .password(passwordEncoder.encode(request.password()))
                .referralCode(generateReferralCode())
                .referredBy(referrer)
                .role(Role.STUDENT)
                .active(true)
                .build();

        User savedUser = userRepository.save(user);

        String token = jwtService.generateToken(savedUser.getEmail());

        return createAuthResponse(savedUser, token);
    }

    // --------------------------------------------------
    // NORMAL STUDENT LOGIN
    // --------------------------------------------------

    public AuthResponse login(LoginRequest request) {

        String identifier = request.identifier().trim();

        User user = userRepository
                .findByEmailOrMobileNumber(
                        identifier.toLowerCase(Locale.ROOT),
                        identifier
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid email/mobile or password"
                        ));

        if (!user.isActive()) {
            throw new IllegalArgumentException("Your account is inactive");
        }

        if (!passwordEncoder.matches(
                request.password(),
                user.getPassword())) {

            throw new IllegalArgumentException(
                    "Invalid email/mobile or password"
            );
        }

        String token = jwtService.generateToken(user.getEmail());

        return createAuthResponse(user, token);
    }

    // --------------------------------------------------
    // GOOGLE REGISTRATION
    // --------------------------------------------------

    @Transactional
    public AuthResponse googleRegister(GoogleRegisterRequest request) {

        GoogleIdToken.Payload payload =
                verifyGoogleCredential(request.credential());

        String googleId = payload.getSubject();
        String email = payload.getEmail().trim().toLowerCase(Locale.ROOT);
        String fullName = (String) payload.get("name");

        // Existing Google account: log in instead of registering again.
        User existingGoogleUser = userRepository
                .findByGoogleId(googleId)
                .orElse(null);

        if (existingGoogleUser != null) {
            return authenticateGoogleUser(existingGoogleUser);
        }

        // Link an existing account if the verified Google email matches.
        User existingEmailUser = userRepository
                .findByEmail(email)
                .orElse(null);

        if (existingEmailUser != null) {

            if (existingEmailUser.getGoogleId() != null &&
                    !existingEmailUser.getGoogleId().equals(googleId)) {

                throw new IllegalArgumentException(
                        "This email is already linked to another Google account"
                );
            }

            existingEmailUser.setGoogleId(googleId);

            User savedUser = userRepository.save(existingEmailUser);

            return authenticateGoogleUser(savedUser);
        }

        // Validate mobile number uniqueness.
        String mobile = request.mobileNumber().trim();

        if (userRepository.existsByMobileNumber(mobile)) {
            throw new IllegalArgumentException(
                    "Mobile number already registered"
            );
        }

        // Validate optional referral code.
        User referrer = validateReferralCode(request.referralCode());

        // Generate a random password because the database
        // requires a non-null password.
        String randomPassword = UUID.randomUUID().toString();

        User user = User.builder()
                .fullName(fullName)
                .collegeName(request.collegeName().trim())
                .email(email)
                .branch(request.branch().trim())
                .mobileNumber(mobile)
                .password(passwordEncoder.encode(randomPassword))
                .googleId(googleId)
                .referralCode(generateReferralCode())
                .referredBy(referrer)
                .role(Role.STUDENT)
                .active(true)
                .build();

        User savedUser = userRepository.save(user);

        String token = jwtService.generateToken(savedUser.getEmail());

        return createAuthResponse(savedUser, token);
    }

    // --------------------------------------------------
    // GOOGLE LOGIN
    // --------------------------------------------------

    @Transactional
    public AuthResponse googleLogin(GoogleLoginRequest request) {

        GoogleIdToken.Payload payload =
                verifyGoogleCredential(request.credential());

        String googleId = payload.getSubject();
        String email = payload.getEmail().trim().toLowerCase(Locale.ROOT);

        // Find by Google's unique account ID first.
        User user = userRepository
                .findByGoogleId(googleId)
                .orElse(null);

        // If not linked, check whether a normal account exists
        // with the same verified Google email.
        if (user == null) {

            user = userRepository.findByEmail(email)
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "Account not found. Please register first."
                            ));

            if (user.getGoogleId() != null &&
                    !user.getGoogleId().equals(googleId)) {

                throw new IllegalArgumentException(
                        "This email is already linked to another Google account"
                );
            }

            // Link the verified Google account to the existing user.
            user.setGoogleId(googleId);
            user = userRepository.save(user);
        }

        return authenticateGoogleUser(user);
    }

    // --------------------------------------------------
    // GOOGLE TOKEN VERIFICATION
    // --------------------------------------------------

    private GoogleIdToken.Payload verifyGoogleCredential(String credential) {

        try {

            GoogleIdToken idToken = googleVerifier.verify(credential);

            if (idToken == null) {
                throw new IllegalArgumentException(
                        "Invalid Google credential"
                );
            }

            GoogleIdToken.Payload payload = idToken.getPayload();

            if (!Boolean.TRUE.equals(payload.getEmailVerified())) {
                throw new IllegalArgumentException(
                        "Google email is not verified"
                );
            }

            if (payload.getEmail() == null ||
                    payload.getSubject() == null) {

                throw new IllegalArgumentException(
                        "Google account information is incomplete"
                );
            }

            return payload;

        } catch (GeneralSecurityException | IOException exception) {

            throw new IllegalArgumentException(
                    "Unable to verify Google account"
            );
        }
    }

    // --------------------------------------------------
    // GOOGLE USER AUTHENTICATION
    // --------------------------------------------------

    private AuthResponse authenticateGoogleUser(User user) {

        if (!user.isActive()) {
            throw new IllegalArgumentException(
                    "Your account is inactive"
            );
        }

        String token = jwtService.generateToken(user.getEmail());

        return createAuthResponse(user, token);
    }

    // --------------------------------------------------
    // REFERRAL CODE VALIDATION
    // --------------------------------------------------

    private User validateReferralCode(String referralCode) {

        if (referralCode == null || referralCode.isBlank()) {
            return null;
        }

        String code = referralCode.trim().toUpperCase(Locale.ROOT);

        return userRepository.findByReferralCodeIgnoreCase(code)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid referral code"
                        ));
    }

    // --------------------------------------------------
    // GENERATE UNIQUE REFERRAL CODE
    // --------------------------------------------------

    private String generateReferralCode() {

        String code;

        do {

            StringBuilder builder = new StringBuilder("UNI");

            for (int i = 0; i < 7; i++) {

                int index = secureRandom.nextInt(CHARACTERS.length());

                builder.append(CHARACTERS.charAt(index));
            }

            code = builder.toString();

        } while (userRepository.existsByReferralCode(code));

        return code;
    }

    // --------------------------------------------------
    // CREATE AUTH RESPONSE
    // --------------------------------------------------

    private AuthResponse createAuthResponse(User user, String token) {

        return new AuthResponse(
                token,
                "Bearer",
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().name(),
                user.getReferralCode()
        );
    }
    // --------------------------------------------------
// FETCH VERIFIED GOOGLE PROFILE
// --------------------------------------------------

public GoogleProfileResponse getGoogleProfile(
        GoogleLoginRequest request
) {

    GoogleIdToken.Payload payload =
            verifyGoogleCredential(request.credential());

    String googleId = payload.getSubject();
    String email = payload.getEmail().trim()
            .toLowerCase(Locale.ROOT);

    String fullName = (String) payload.get("name");
    String picture = (String) payload.get("picture");

    return new GoogleProfileResponse(
            googleId,
            fullName,
            email,
            picture
    );
}
}