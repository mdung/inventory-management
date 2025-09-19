package com.inventory.auth.infrastructure.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@Slf4j
public class TenantInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String path = request.getRequestURI();
        
        // Skip tenant validation for authentication, health, and error endpoints
        if (path.startsWith("/api/v1/auth") || path.startsWith("/actuator") || path.startsWith("/error") || path.startsWith("/api/error")) {
            return true;
        }

        String tenantId = request.getHeader("X-Tenant-ID");
        
        if (tenantId == null || tenantId.trim().isEmpty()) {
            log.warn("Missing X-Tenant-ID header for request: {} {}", request.getMethod(), path);
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"error\":\"Missing X-Tenant-ID header\"}");
            return false;
        }

        // Store tenant ID in request attributes for later use
        request.setAttribute("tenantId", tenantId.trim());
        
        log.debug("Tenant ID validated: {} for request: {} {}", tenantId, request.getMethod(), path);
        return true;
    }
}
