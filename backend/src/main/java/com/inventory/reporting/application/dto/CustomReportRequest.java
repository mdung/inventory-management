package com.inventory.reporting.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO for custom report request.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomReportRequest {
    
    private String reportType;
    private Map<String, Object> criteria;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String format; // PDF, EXCEL, CSV, JSON
}
