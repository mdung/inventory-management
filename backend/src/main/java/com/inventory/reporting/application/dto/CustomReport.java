package com.inventory.reporting.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO for custom report response.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomReport {
    
    private String reportType;
    private Map<String, Object> criteria;
    private Map<String, Object> data;
    private LocalDateTime generatedAt;
}
