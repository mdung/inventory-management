package com.inventory.auth.infrastructure.controller;

import com.inventory.auth.domain.entity.User;
import com.inventory.auth.infrastructure.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/test")
@RequiredArgsConstructor
public class TestController {

    private final UserRepository userRepository;

    @GetMapping("/users")
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @GetMapping("/users/by-tenant")
    public List<User> getUsersByTenant(@RequestParam String tenantId) {
        return userRepository.findByTenantId(tenantId, PageRequest.of(0, 100)).getContent();
    }

    @GetMapping("/users/by-username")
    public User getUserByUsername(@RequestParam String tenantId, @RequestParam String username) {
        return userRepository.findByTenantIdAndUsername(tenantId, username).orElse(null);
    }
}
