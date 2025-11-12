package com.inventory.auth;

import com.inventory.auth.domain.entity.User;
import com.inventory.auth.infrastructure.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

@SpringBootTest
@ActiveProfiles("test")
public class AuthenticationTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    public void testUserExists() {
        // Test if the admin user exists with correct username
        List<User> users = userRepository.findByTenantId("550e8400-e29b-41d4-a716-446655440001", 
            org.springframework.data.domain.PageRequest.of(0, 10)).getContent();
        
        System.out.println("Found " + users.size() + " users:");
        for (User user : users) {
            System.out.println("User: " + user.getUsername() + " (email: " + user.getEmail() + ")");
        }
        
        // Check if admin user exists
        boolean adminExists = users.stream()
            .anyMatch(user -> "admin".equals(user.getUsername()));
        
        System.out.println("Admin user exists: " + adminExists);
    }
}




























