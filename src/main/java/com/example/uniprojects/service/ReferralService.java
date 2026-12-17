package com.example.uniprojects.service;

import com.example.uniprojects.dto.ReferralPreviewResponse;
import com.example.uniprojects.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReferralService {

    private final UserRepository userRepository;

    public ReferralPreviewResponse verifyReferralCode(String code) {

        if (code == null || code.isBlank()) {
            return new ReferralPreviewResponse(
                    false, null, "Enter a referral code"
            );
        }

        return userRepository.findByReferralCodeIgnoreCase(code.trim())
                .map(user -> new ReferralPreviewResponse(
                        true,
                        user.getFullName(),
                        "Referral code applied successfully"
                ))
                .orElseGet(() -> new ReferralPreviewResponse(
                        false,
                        null,
                        "Invalid referral code"
                ));
    }
}