package com.inventory.auth.application.service;

import com.inventory.auth.domain.entity.User;
import com.inventory.auth.domain.entity.UserStatus;
import com.inventory.auth.infrastructure.repository.UserRepository;
import com.inventory.auth.application.dto.LoginRequest;
import com.inventory.auth.application.dto.LoginResponse;
import com.inventory.auth.application.dto.RefreshTokenRequest;
import com.inventory.auth.application.dto.RefreshTokenResponse;
import com.inventory.common.domain.exception.AuthenticationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public LoginResponse login(LoginRequest request) {
        log.info("=== LOGIN ATTEMPT START ===");
        log.info("Login request received - Username: {}, TenantId: {}", request.username(), request.tenantId());

        try {
            // Check user existence
            var userOptional = userRepository.findByTenantIdAndUsername(request.tenantId(), request.username());
            if (userOptional.isEmpty()) {
                log.error("User not found - Username: {}, TenantId: {}", request.username(), request.tenantId());
                handleFailedLogin(request.tenantId(), request.username());
                throw new AuthenticationException("User not found");
            }

            User dbUser = userOptional.get();
            log.info("User found in DB - ID: {}, Status: {}", dbUser.getId(), dbUser.getStatus());

            // Manual password check
            boolean passwordMatches = passwordEncoder.matches(request.password(), dbUser.getPasswordHash());
            log.info("Manual password check result: {}", passwordMatches);
            if (!passwordMatches) {
                handleFailedLogin(request.tenantId(), request.username());
                throw new AuthenticationException("Invalid credentials");
            }

            // Authenticate with Spring Security
            String springSecurityUsername = request.tenantId() + ":" + request.username();
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(springSecurityUsername, request.password())
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Reload user
            User user = userRepository.findByTenantIdAndUsername(request.tenantId(), request.username())
                    .orElseThrow(() -> new AuthenticationException("User not found"));

            // Validate status
            validateUserStatus(user);

            // Update last login
            user.updateLastLogin();
            userRepository.save(user);

            // Generate tokens
            String accessToken = jwtService.generateAccessToken(user.getUsername(), user.getTenantId(), user.getId().toString());
            String refreshToken = jwtService.generateRefreshToken(user.getUsername(), user.getTenantId(), user.getId().toString());

            log.info("=== LOGIN SUCCESS ===");
            return LoginResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .tokenType("Bearer")
                    .expiresIn(3600L)
                    .userId(user.getId())
                    .username(user.getUsername())
                    .fullName(user.getFullName())
                    .tenantId(user.getTenantId())
                    .build();

        } catch (BadCredentialsException e) {
            handleFailedLogin(request.tenantId(), request.username());
            throw new AuthenticationException("Invalid credentials");
        } catch (LockedException e) {
            throw new AuthenticationException("Account is locked");
        } catch (Exception e) {
            log.error("=== LOGIN FAILED - GENERAL ERROR ===", e);
            throw new AuthenticationException("Authentication failed");
        }
    }

    public RefreshTokenResponse refreshToken(RefreshTokenRequest request) {
        if (!jwtService.validateToken(request.refreshToken())) {
            throw new AuthenticationException("Invalid refresh token");
        }

        String username = jwtService.extractUsername(request.refreshToken());
        String tenantId = jwtService.extractTenantId(request.refreshToken());
        String userId = jwtService.extractUserId(request.refreshToken());

        User user = userRepository.findByTenantIdAndUsername(tenantId, username)
                .orElseThrow(() -> new AuthenticationException("User not found"));

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new AuthenticationException("User account is not active");
        }

        String newAccessToken = jwtService.generateAccessToken(username, tenantId, userId);

        return RefreshTokenResponse.builder()
                .accessToken(newAccessToken)
                .tokenType("Bearer")
                .expiresIn(3600L)
                .build();
    }

    public void logout(String token) {
        try {
            String username = jwtService.extractUsername(token);
            String tenantId = jwtService.extractTenantId(token);
            log.info("User {} logged out from tenant {}", username, tenantId);
        } catch (Exception e) {
            log.warn("Error during logout: {}", e.getMessage());
        }
    }

    private void validateUserStatus(User user) {
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new AuthenticationException("User account is not active. Status: " + user.getStatus());
        }
        if (!user.isAccountNonLocked()) {
            throw new AuthenticationException("User account is locked");
        }
        if (!user.isCredentialsNonExpired()) {
            throw new AuthenticationException("User credentials have expired");
        }
        if (!user.isEnabled()) {
            throw new AuthenticationException("User is disabled");
        }
    }

    private void handleFailedLogin(String tenantId, String username) {
        userRepository.findByTenantIdAndUsername(tenantId, username)
                .ifPresent(user -> {
                    user.incrementFailedLoginAttempts();
                    if (user.getFailedLoginAttempts() >= 5) {
                        user.lockAccount(LocalDateTime.now().plusMinutes(30));
                        log.warn("User account {} locked due to too many failed attempts", username);
                    }
                    userRepository.save(user);
                });
    }
}
