package com.example.uniprojects.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class BrevoEmailService {

    private final RestClient brevoRestClient;

    @Value("${brevo.sender.name}")
    private String senderName;

    @Value("${brevo.sender.email}")
    private String senderEmail;

    public BrevoEmailService(RestClient brevoRestClient) {

        this.brevoRestClient = brevoRestClient;
    }

    public void sendOtpEmail(String email, String otp) {

        String html = """
                <html>
                <body style="font-family:Arial,sans-serif;
                             background:#f8f5fc;
                             padding:30px;">

                    <div style="max-width:500px;
                                margin:auto;
                                background:white;
                                padding:30px;
                                border-radius:15px;">

                        <h2 style="color:#54218A;">
                            UniProjects
                        </h2>

                        <h3>Password Reset Request</h3>

                        <p>
                            We received a request to reset your password.
                        </p>

                        <p>Your verification OTP is:</p>

                        <h1 style="letter-spacing:8px;
                                   color:#54218A;">
                            %s
                        </h1>

                        <p>
                            This OTP expires in 5 minutes.
                        </p>

                        <p>
                            If you did not request this,
                            you can ignore this email.
                        </p>

                        <hr/>

                        <p style="color:#888;font-size:12px;">
                            UniProjects Security Team
                        </p>

                    </div>

                </body>
                </html>
                """.formatted(otp);

        Map<String, Object> request = Map.of(

                "sender",
                Map.of(
                        "name", senderName,
                        "email", senderEmail
                ),

                "to",
                List.of(
                        Map.of("email", email)
                ),

                "subject",
                "UniProjects - Password Reset OTP",

                "htmlContent",
                html
        );

        brevoRestClient.post()
                .uri("/smtp/email")
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }
}