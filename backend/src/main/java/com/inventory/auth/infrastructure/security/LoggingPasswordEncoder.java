package com.inventory.auth.infrastructure.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;

@Slf4j
public class LoggingPasswordEncoder implements PasswordEncoder {
    
    private final PasswordEncoder delegate;
    
    public LoggingPasswordEncoder(PasswordEncoder delegate) {
        this.delegate = delegate;
    }
    
    @Override
    public String encode(CharSequence rawPassword) {
        log.info("=== PASSWORD ENCODER - ENCODE ===");
        log.info("Encoding password with length: {}", rawPassword != null ? rawPassword.length() : "NULL");
        String encoded = delegate.encode(rawPassword);
        log.info("Encoded password: {}", encoded != null ? encoded.substring(0, Math.min(20, encoded.length())) + "..." : "NULL");
        return encoded;
    }
    
    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        log.info("=== PASSWORD ENCODER - MATCHES ===");
        log.info("Raw password length: {}", rawPassword != null ? rawPassword.length() : "NULL");
        log.info("Raw password: {}", rawPassword);
        log.info("Encoded password: {}", encodedPassword != null ? encodedPassword.substring(0, Math.min(20, encodedPassword.length())) + "..." : "NULL");
        
        boolean matches = delegate.matches(rawPassword, encodedPassword);
        log.info("Password match result: {}", matches);
        log.info("=== PASSWORD ENCODER - MATCHES COMPLETE ===");
        return matches;
    }
}


