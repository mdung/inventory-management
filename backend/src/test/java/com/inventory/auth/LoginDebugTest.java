package com.inventory.auth;

import com.inventory.auth.application.dto.LoginRequest;
import com.inventory.auth.application.service.AuthenticationService;
import com.inventory.auth.domain.entity.User;
import com.inventory.auth.infrastructure.repository.UserRepository;
import com.inventory.auth.infrastructure.security.CustomUserDetailsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

@SpringBootTest
@ActiveProfiles("test")
public class LoginDebugTest {
    
    @Autowired
    private AuthenticationService authenticationService;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private CustomUserDetailsService userDetailsService;
    
    @Test
    public void debugLoginProcess() {
        System.out.println("=== LOGIN DEBUG TEST START ===");
        
        // Test data from the database screenshot
        String tenantId = "550e8400-e29b-41d4-a716-446655440010";
        String username = "admin";
        String password = "admin123";
        
        System.out.println("Testing login with:");
        System.out.println("  Tenant ID: " + tenantId);
        System.out.println("  Username: " + username);
        System.out.println("  Password: " + password);
        
        // Step 1: Check if user exists in database
        System.out.println("\n=== STEP 1: DATABASE USER LOOKUP ===");
        Optional<User> userOptional = userRepository.findByTenantIdAndUsername(tenantId, username);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            System.out.println("✓ User found in database:");
            System.out.println("  ID: " + user.getId());
            System.out.println("  Email: " + user.getEmail());
            System.out.println("  Status: " + user.getStatus());
            System.out.println("  Password Hash: " + (user.getPasswordHash() != null ? 
                user.getPasswordHash().substring(0, Math.min(30, user.getPasswordHash().length())) + "..." : "NULL"));
            
            // Step 2: Test password manually
            System.out.println("\n=== STEP 2: MANUAL PASSWORD VERIFICATION ===");
            boolean passwordMatches = passwordEncoder.matches(password, user.getPasswordHash());
            System.out.println("Password matches: " + passwordMatches);
            
            if (!passwordMatches) {
                System.out.println("❌ Password verification failed!");
                System.out.println("Let's test with different approaches:");
                
                // Test with {bcrypt} prefix
                String prefixedHash = "{bcrypt}" + user.getPasswordHash();
                boolean prefixedMatches = passwordEncoder.matches(password, prefixedHash);
                System.out.println("With {bcrypt} prefix: " + prefixedMatches);
                
                // Generate a new hash for comparison
                String newHash = passwordEncoder.encode(password);
                System.out.println("New hash for 'admin123': " + newHash);
                boolean newHashMatches = passwordEncoder.matches(password, newHash);
                System.out.println("New hash matches: " + newHashMatches);
            } else {
                System.out.println("✓ Password verification successful!");
            }
        } else {
            System.out.println("❌ User not found in database!");
        }
        
        // Step 3: Test UserDetailsService
        System.out.println("\n=== STEP 3: USER DETAILS SERVICE TEST ===");
        try {
            String springSecurityUsername = tenantId + ":" + username;
            System.out.println("Testing UserDetailsService with: " + springSecurityUsername);
            var userDetails = userDetailsService.loadUserByUsername(springSecurityUsername);
            System.out.println("✓ UserDetails loaded successfully: " + userDetails.getUsername());
        } catch (Exception e) {
            System.out.println("❌ UserDetailsService failed: " + e.getMessage());
        }
        
        // Step 4: Test actual login
        System.out.println("\n=== STEP 4: ACTUAL LOGIN TEST ===");
        try {
            LoginRequest loginRequest = new LoginRequest(tenantId, username, password);
            var response = authenticationService.login(loginRequest);
            System.out.println("✓ Login successful!");
            System.out.println("  Access Token: " + (response.accessToken() != null ? "Generated" : "NULL"));
            System.out.println("  User ID: " + response.userId());
        } catch (Exception e) {
            System.out.println("❌ Login failed: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("\n=== LOGIN DEBUG TEST COMPLETE ===");
    }
    
    @Test
    public void testPasswordEncoder() {
        System.out.println("=== PASSWORD ENCODER TEST ===");
        
        String password = "admin123";
        String hashFromDb = "$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa";
        String prefixedHash = "{bcrypt}$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa";
        
        System.out.println("Testing password: " + password);
        System.out.println("Hash from DB: " + hashFromDb);
        System.out.println("Prefixed hash: " + prefixedHash);
        
        boolean directMatch = passwordEncoder.matches(password, hashFromDb);
        boolean prefixedMatch = passwordEncoder.matches(password, prefixedHash);
        
        System.out.println("Direct match: " + directMatch);
        System.out.println("Prefixed match: " + prefixedMatch);
        
        // Generate new hash
        String newHash = passwordEncoder.encode(password);
        System.out.println("New hash: " + newHash);
        boolean newMatch = passwordEncoder.matches(password, newHash);
        System.out.println("New hash match: " + newMatch);
    }
}


