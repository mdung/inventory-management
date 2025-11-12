package com.inventory.auth;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordHashGenerator {
    
    public static void main(String[] args) {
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
}



























