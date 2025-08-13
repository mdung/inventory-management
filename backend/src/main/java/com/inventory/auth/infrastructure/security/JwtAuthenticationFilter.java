package com.inventory.auth.infrastructure.security;

import com.inventory.auth.application.service.JwtService;
import com.inventory.auth.domain.entity.User;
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
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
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

            jwt = authHeader.substring(7);
            
            // Extract username and tenant from JWT
            username = jwtService.extractUsername(jwt);
            tenantId = jwtService.extractTenantId(jwt);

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
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    
                    // Update last login time
                    try {
                        User user = userRepository.findByTenantIdAndUsername(tenantId, username).orElse(null);
                        if (user != null) {
                            user.updateLastLogin();
                            userRepository.save(user);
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
