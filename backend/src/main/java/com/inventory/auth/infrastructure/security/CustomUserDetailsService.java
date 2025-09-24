package com.inventory.auth.infrastructure.security;

import com.inventory.auth.domain.entity.User;
import com.inventory.auth.infrastructure.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.info("=== CUSTOM USER DETAILS SERVICE ===");
        log.info("loadUserByUsername called with username: {}", username);
        
        // Username format: tenantId:username
        String[] parts = username.split(":", 2);
        if (parts.length != 2) {
            log.error("Invalid username format. Expected: tenantId:username, got: {}", username);
            throw new UsernameNotFoundException("Invalid username format. Expected: tenantId:username");
        }

        String tenantId = parts[0];
        String actualUsername = parts[1];

        log.info("Parsed tenantId: {}, actualUsername: {}", tenantId, actualUsername);

        User user = userRepository.findByTenantIdAndUsername(tenantId, actualUsername)
                .orElseThrow(() -> {
                    log.error("User not found with tenant: {} and username: {}", tenantId, actualUsername);
                    return new UsernameNotFoundException(
                            String.format("User not found with tenant: %s and username: %s", tenantId, actualUsername));
                });

        log.info("User found - ID: {}, Email: {}, Status: {}, Password Hash: {}", 
            user.getId(), user.getEmail(), user.getStatus(), 
            user.getPasswordHash() != null ? user.getPasswordHash().substring(0, Math.min(20, user.getPasswordHash().length())) + "..." : "NULL");
        
        log.info("=== CUSTOM USER DETAILS SERVICE COMPLETE ===");
        return user;
    }
}
