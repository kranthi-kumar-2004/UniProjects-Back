package com.example.uniprojects.security;

import com.example.uniprojects.entity.User;
import com.example.uniprojects.repository.UserRepository;
import com.example.uniprojects.service.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger =
            LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UserRepository userRepository
    ) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    // Skip JWT authentication for public authentication endpoints

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        return request.getServletPath().startsWith("/api/auth/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        logger.info("========== JWT FILTER ==========");
        logger.info("Method: {}", request.getMethod());
        logger.info("URI: {}", request.getRequestURI());
        logger.info(
                "Authorization header present: {}",
                authHeader != null
        );

        // No JWT token provided

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {

            logger.warn("JWT missing or invalid Bearer format");

            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        try {

            // Extract email from JWT

            String email = jwtService.extractUsername(token);

            logger.info("JWT subject extracted successfully");

            // Find user

            User user = userRepository.findByEmail(email)
                    .orElse(null);

            if (user == null || !user.isActive()) {

                logger.warn("User missing or inactive");

                filterChain.doFilter(request, response);
                return;
            }

            // Validate JWT

            if (!jwtService.isTokenValid(token, email)) {

                logger.warn("JWT validation failed");

                filterChain.doFilter(request, response);
                return;
            }

            // Set user authority

            var authorities = List.of(
                    new SimpleGrantedAuthority(
                            "ROLE_" + user.getRole().name()
                    )
            );

            // Create authentication object

            var authentication =
                    new UsernamePasswordAuthenticationToken(
                            user.getEmail(),
                            null,
                            authorities
                    );

            authentication.setDetails(
                    new WebAuthenticationDetailsSource()
                            .buildDetails(request)
            );

            // Store authentication in SecurityContext

            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

            logger.info("JWT AUTHENTICATED: {}", email);

        } catch (Exception exception) {

            SecurityContextHolder.clearContext();

            logger.error(
                    "JWT ERROR: {}",
                    exception.getMessage(),
                    exception
            );
        }

        filterChain.doFilter(request, response);
    }
}