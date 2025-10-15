package com.inventory.auth.infrastructure.security;

import com.inventory.auth.application.service.JwtService;
import com.inventory.auth.infrastructure.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final UserRepository userRepository;

    @Override
    protected boolean shouldNotFilter(@org.springframework.lang.NonNull HttpServletRequest request) {
        String uri = request.getRequestURI();
        // Skip JWT processing for auth endpoints to allow login/refresh without interference
        return uri.startsWith("/api/v1/auth") || uri.startsWith("/v1/auth");
    }

    @Override
    protected void doFilterInternal(
            @org.springframework.lang.NonNull HttpServletRequest request,
            @org.springframework.lang.NonNull HttpServletResponse response,
            @org.springframework.lang.NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        
        try {
            final String authHeader = request.getHeader("Authorization");
            final String jwt;
            final String username;
            final String tenantId;

            // Check if Authorization header is present and valid
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                filterChain.doFilter(request, response);
                return;
            }

            jwt = authHeader.substring(7).trim();
            
            // Validate JWT format (should not contain spaces)
            if (jwt.contains(" ")) {
                log.warn("JWT token contains invalid characters (spaces): {}", jwt);
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
            
            // Extract username and tenant from JWT
            try {
                username = jwtService.extractUsername(jwt);
                tenantId = jwtService.extractTenantId(jwt);
            } catch (Exception e) {
                log.warn("Failed to extract claims from JWT token: {}", e.getMessage());
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }

            // Validate tenant ID header
            String headerTenantId = request.getHeader("X-Tenant-ID");
            if (headerTenantId == null || !headerTenantId.equals(tenantId)) {
                log.warn("Tenant ID mismatch or missing. Header: {}, JWT: {}", headerTenantId, tenantId);
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }

            // If user is not authenticated and JWT is valid
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(tenantId + ":" + username);
                
                if (jwtService.validateToken(jwt)) {
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            tenantId + ":" + username,  // Use tenantId:username as principal
                            null,
                            userDetails.getAuthorities()
                    );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    
                    // Update last login time (bypass optimistic locking on the entity)
                    try {
                        int updated = userRepository.updateLastLogin(tenantId, username, java.time.LocalDateTime.now());
                        if (updated == 0) {
                            log.debug("No user updated for last login: {} in tenant {}", username, tenantId);
                        }
                    } catch (Exception e) {
                        log.warn("Failed to update last login time for user: {}", username, e);
                    }
                }
            }
        } catch (Exception e) {
            log.error("Error processing JWT authentication", e);
            // Continue with the filter chain - let other security mechanisms handle it
        }

        filterChain.doFilter(request, response);
    }
}
