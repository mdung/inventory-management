package com.inventory.auth.application.service;

import com.inventory.auth.domain.entity.User;
import com.inventory.auth.domain.entity.UserStatus;
import com.inventory.auth.infrastructure.repository.UserRepository;
import com.inventory.auth.application.dto.LoginRequest;
import com.inventory.auth.application.dto.LoginResponse;
import com.inventory.auth.application.dto.RefreshTokenRequest;
import com.inventory.auth.application.dto.RefreshTokenResponse;
import com.inventory.common.domain.exception.AuthenticationException;
import com.inventory.common.domain.exception.BusinessException;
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
        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password(), new ArrayList<>())
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Get user details
            User user = userRepository.findByTenantIdAndUsername(request.tenantId(), request.username())
                .orElseThrow(() -> new AuthenticationException("User not found"));

            // Validate user status
            validateUserStatus(user);

            // Update last login and reset failed attempts
            user.updateLastLogin();
            userRepository.save(user);

            // Generate tokens
            String accessToken = jwtService.generateAccessToken(user.getUsername(), user.getTenantId(), user.getId().toString());
            String refreshToken = jwtService.generateRefreshToken(user.getUsername(), user.getTenantId(), user.getId().toString());

            log.info("User {} logged in successfully from tenant {}", user.getUsername(), user.getTenantId());

            return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(3600L) // 1 hour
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
            log.error("Login error for user {} in tenant {}: {}", request.username(), request.tenantId(), e.getMessage());
            throw new AuthenticationException("Authentication failed");
        }
    }

    public RefreshTokenResponse refreshToken(RefreshTokenRequest request) {
        try {
            // Validate refresh token
            if (!jwtService.validateToken(request.refreshToken())) {
                throw new AuthenticationException("Invalid refresh token");
            }

            String username = jwtService.extractUsername(request.refreshToken());
            String tenantId = jwtService.extractTenantId(request.refreshToken());
            String userId = jwtService.extractUserId(request.refreshToken());

            // Verify user exists and is active
            User user = userRepository.findByTenantIdAndUsername(tenantId, username)
                .orElseThrow(() -> new AuthenticationException("User not found"));

            if (user.getStatus() != UserStatus.ACTIVE) {
                throw new AuthenticationException("User account is not active");
            }

            // Generate new access token
            String newAccessToken = jwtService.generateAccessToken(username, tenantId, userId);

            log.info("Token refreshed for user {} in tenant {}", username, tenantId);

            return RefreshTokenResponse.builder()
                .accessToken(newAccessToken)
                .tokenType("Bearer")
                .expiresIn(3600L)
                .build();

        } catch (Exception e) {
            log.error("Token refresh error: {}", e.getMessage());
            throw new AuthenticationException("Token refresh failed");
        }
    }

    public void logout(String token) {
        try {
            // Extract user info from token
            String username = jwtService.extractUsername(token);
            String tenantId = jwtService.extractTenantId(token);

            log.info("User {} logged out from tenant {}", username, tenantId);

            // TODO: Implement token blacklisting if needed
            // For now, just log the logout

        } catch (Exception e) {
            log.warn("Error during logout: {}", e.getMessage());
        }
    }

    private void validateUserStatus(User user) {
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new AuthenticationException("User account is not active. Status: " + user.getStatus());
        }

        if (user.isAccountNonLocked()) {
            throw new AuthenticationException("User account is locked");
        }

        if (user.isCredentialsNonExpired()) {
            throw new AuthenticationException("User credentials have expired");
        }
    }

    private void handleFailedLogin(String tenantId, String username) {
        try {
            userRepository.findByTenantIdAndUsername(tenantId, username)
                .ifPresent(user -> {
                    user.incrementFailedLoginAttempts();
                    
                    // Lock account after 5 failed attempts for 30 minutes
                    if (user.getFailedLoginAttempts() >= 5) {
                        user.lockAccount(LocalDateTime.now().plusMinutes(30));
                        log.warn("User account {} locked due to excessive failed login attempts", username);
                    }
                    
                    userRepository.save(user);
                });
        } catch (Exception e) {
            log.error("Error handling failed login for user {} in tenant {}: {}", username, tenantId, e.getMessage());
        }
    }
}
