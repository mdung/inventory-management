package com.inventory.auth;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import com.inventory.auth.infrastructure.repository.UserRepository;
import com.inventory.auth.domain.entity.User;
import java.util.List;

@SpringBootTest
@ActiveProfiles("test")
public class PasswordHashGeneratorTest {
    
    @Autowired
    private UserRepository userRepository;
    
    @Test
    public void generatePasswordHashes() {
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        
        // Generate hash for "password123"
        String password123Hash = passwordEncoder.encode("password123");
        System.out.println("Hash for 'password123': " + password123Hash);
        
        // Generate hash for "admin123"
        String admin123Hash = passwordEncoder.encode("admin123");
        System.out.println("Hash for 'admin123': " + admin123Hash);
        
        // Generate hash for "newpassword"
        String newPasswordHash = passwordEncoder.encode("newpassword");
        System.out.println("Hash for 'newpassword': " + newPasswordHash);
        
        // Verify the hashes
        System.out.println("\nVerification:");
        System.out.println("password123 matches: " + passwordEncoder.matches("password123", password123Hash));
        System.out.println("admin123 matches: " + passwordEncoder.matches("admin123", admin123Hash));
        System.out.println("newpassword matches: " + passwordEncoder.matches("newpassword", newPasswordHash));
    }
    
    @Test
    public void checkUserPasswordHash() {
        try {
            List<User> users = userRepository.findByTenantId("550e8400-e29b-41d4-a716-446655440001", 
                org.springframework.data.domain.PageRequest.of(0, 10)).getContent();
            
            System.out.println("Found " + users.size() + " users:");
            for (User user : users) {
                System.out.println("User: " + user.getUsername() + " | Email: " + user.getEmail() + " | Password Hash: " + user.getPasswordHash());
            }
        } catch (Exception e) {
            System.out.println("Error checking users: " + e.getMessage());
        }
    }
}
