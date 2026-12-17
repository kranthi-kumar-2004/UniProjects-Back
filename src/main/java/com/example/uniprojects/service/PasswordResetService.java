package com.example.uniprojects.service;

import com.example.uniprojects.entity.PasswordResetOtp;
import com.example.uniprojects.repository.PasswordResetOtpRepository;
import com.example.uniprojects.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;

@Service
public class PasswordResetService {

    private final PasswordResetOtpRepository otpRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final BrevoEmailService emailService;

    private final SecureRandom secureRandom = new SecureRandom();

    private static final long OTP_EXPIRATION_MINUTES = 5;
    private static final long RESEND_COOLDOWN_SECONDS = 60;
    private static final int MAX_ATTEMPTS = 5;

    public PasswordResetService(
            PasswordResetOtpRepository otpRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            BrevoEmailService emailService
    ) {
        this.otpRepository = otpRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    // STEP 1: SEND OTP

    @Transactional
    public boolean sendOtp(String email) {

        email = normalizeEmail(email);

        var user = userRepository.findByEmail(email);

        if (user.isEmpty()) {
            return false;
        }

        LocalDateTime now = LocalDateTime.now();

        var existing = otpRepository.findByEmail(email);

        if (existing.isPresent()) {

            PasswordResetOtp oldRecord = existing.get();

            if (oldRecord.getLastSentAt() != null) {

                LocalDateTime nextAllowedTime =
                        oldRecord.getLastSentAt()
                                .plusSeconds(RESEND_COOLDOWN_SECONDS);

                if (nextAllowedTime.isAfter(now)) {

                    long remaining =
                            Math.max(1, Duration.between(
                                    now,
                                    nextAllowedTime
                            ).getSeconds());

                    throw new ResponseStatusException(
                            HttpStatus.TOO_MANY_REQUESTS,
                            "Please wait " + remaining +
                                    " seconds before requesting another OTP."
                    );
                }
            }
        }

        // Generate OTP

        String otp = String.format(
                "%06d",
                secureRandom.nextInt(1_000_000)
        );

        PasswordResetOtp record = existing.orElseGet(
                PasswordResetOtp::new
        );

        record.setEmail(email);

        record.setOtpHash(
                passwordEncoder.encode(otp)
        );

        record.setExpiresAt(
                now.plusMinutes(OTP_EXPIRATION_MINUTES)
        );

        record.setLastSentAt(now);

        record.setAttempts(0);

        otpRepository.save(record);

        // Send email

        try {

            emailService.sendOtpEmail(email, otp);

        } catch (Exception ex) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to send OTP email. Please try again."
            );
        }

        return true;
    }

    // STEP 2: VERIFY OTP

    public void verifyOtp(String email, String otp) {

        email = normalizeEmail(email);

        validateOtpWithTransaction(email, otp);
    }

    @Transactional
    public void validateOtpWithTransaction(
            String email,
            String otp
    ) {

        PasswordResetOtp record = otpRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Invalid or expired OTP."
                        )
                );

        validateOtp(record, otp);
    }

    // STEP 3: RESET PASSWORD

    @Transactional
    public void resetPassword(
            String email,
            String otp,
            String newPassword,
            String confirmPassword
    ) {

        email = normalizeEmail(email);

        if (!newPassword.equals(confirmPassword)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Passwords do not match."
            );
        }

        if (newPassword.length() < 8) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password must contain at least 8 characters."
            );
        }

        PasswordResetOtp record = otpRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Invalid or expired OTP."
                        )
                );

        validateOtp(record, otp);

        var user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found."
                        )
                );

        user.setPassword(
                passwordEncoder.encode(newPassword)
        );

        userRepository.save(user);

        otpRepository.delete(record);
    }

    // OTP VALIDATION

    private void validateOtp(
            PasswordResetOtp record,
            String otp
    ) {

        LocalDateTime now = LocalDateTime.now();

        if (!record.getExpiresAt().isAfter(now)) {

            otpRepository.delete(record);

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "OTP has expired. Please request a new OTP."
            );
        }

        if (record.getAttempts() >= MAX_ATTEMPTS) {

            otpRepository.delete(record);

            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Too many incorrect attempts. Request a new OTP."
            );
        }

        if (!passwordEncoder.matches(
                otp,
                record.getOtpHash()
        )) {

            record.setAttempts(
                    record.getAttempts() + 1
            );

            otpRepository.saveAndFlush(record);

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Incorrect OTP."
            );
        }
    }

    // NORMALIZE EMAIL

    private String normalizeEmail(String email) {

        return email.trim().toLowerCase();
    }
}