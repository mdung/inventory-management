package com.inventory.auth.infrastructure.security;

import com.inventory.auth.domain.entity.User;
import com.inventory.auth.infrastructure.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Username format: tenantId:username
        String[] parts = username.split(":", 2);
        if (parts.length != 2) {
            throw new UsernameNotFoundException("Invalid username format. Expected: tenantId:username");
        }

        String tenantId = parts[0];
        String actualUsername = parts[1];

        log.debug("Loading user details for tenant: {} and username: {}", tenantId, actualUsername);

        User user = userRepository.findByTenantIdAndUsername(tenantId, actualUsername)
                .orElseThrow(() -> new UsernameNotFoundException(
                        String.format("User not found with tenant: %s and username: %s", tenantId, actualUsername)));

        log.debug("User found: {}", user.getUsername());
        return user;
    }
}
