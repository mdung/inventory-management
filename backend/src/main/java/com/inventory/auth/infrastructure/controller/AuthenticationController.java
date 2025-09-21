package com.inventory.auth.infrastructure.controller;

import com.inventory.auth.application.dto.LoginRequest;
import com.inventory.auth.application.dto.LoginResponse;
import com.inventory.auth.application.dto.RefreshTokenRequest;
import com.inventory.auth.application.dto.RefreshTokenResponse;
import com.inventory.auth.application.service.AuthenticationService;
import com.inventory.common.domain.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "Authentication management endpoints")
public class AuthenticationController {

	private final AuthenticationService authenticationService;

	@PostMapping("/login")
	@Operation(summary = "User login", description = "Authenticate user and return JWT tokens")
	public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
		log.info("=== AUTHENTICATION CONTROLLER ===");
		log.info("Login request received - Username: {}, TenantId: {}", request.username(), request.tenantId());
		log.info("Request body: {}", request);
		
		try {
			LoginResponse response = authenticationService.login(request);
			log.info("Login successful for user {} in tenant {}", request.username(), request.tenantId());
			return ResponseEntity.ok(ApiResponse.success(response, "Login successful"));
		} catch (Exception e) {
			log.error("=== LOGIN FAILED IN CONTROLLER ===");
			log.error("Login failed for user {} in tenant {}: {}", request.username(), request.tenantId(), e.getMessage(), e);
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
				.body(ApiResponse.error("Authentication failed: " + e.getMessage()));
		}
	}

	@PostMapping("/refresh")
	@Operation(summary = "Refresh token", description = "Refresh access token using refresh token")
	public ResponseEntity<ApiResponse<RefreshTokenResponse>> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
		try {
			RefreshTokenResponse response = authenticationService.refreshToken(request);
			return ResponseEntity.ok(ApiResponse.success(response, "Token refreshed successfully"));
		} catch (Exception e) {
			log.error("Token refresh failed: {}", e.getMessage());
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
				.body(ApiResponse.error("Token refresh failed: " + e.getMessage()));
		}
	}

	@PostMapping("/logout")
	@Operation(summary = "User logout", description = "Logout user and invalidate tokens")
	public ResponseEntity<ApiResponse<Void>> logout(HttpServletRequest request) {
		try {
			String token = extractTokenFromRequest(request);
			if (token != null) {
				authenticationService.logout(token);
			}
			return ResponseEntity.ok(ApiResponse.success(null, "Logout successful"));
		} catch (Exception e) {
			log.error("Logout failed: {}", e.getMessage());
			return ResponseEntity.ok(ApiResponse.success(null, "Logout completed"));
		}
	}

	@GetMapping("/health")
	@Operation(summary = "Health check", description = "Check authentication service health")
	public ResponseEntity<ApiResponse<String>> health() {
		return ResponseEntity.ok(ApiResponse.success("Authentication service is running", "Service healthy"));
	}

	private String extractTokenFromRequest(HttpServletRequest request) {
		String bearerToken = request.getHeader("Authorization");
		if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
			return bearerToken.substring(7);
		}
		return null;
	}
}
