package com.inventory.inventory.domain.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Comprehensive service for quality management and control.
 * Provides quality inspection, compliance monitoring, defect tracking, and quality analytics.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class QualityManagementService {

    private final Map<String, QualityAnalysis> qualityCache = new ConcurrentHashMap<>();
    private final Random random = new Random(); // For simulation purposes

    /**
     * Quality analysis result containing inspection data and recommendations
     */
    public static class QualityAnalysis {
        private String analysisId;
        private String tenantId;
        private String entityType;
        private String entityId;
        private String analysisType;
        private BigDecimal qualityScore;
        private String qualityGrade;
        private List<String> defects;
        private List<String> recommendations;
        private Map<String, Object> metrics;
        private LocalDateTime analyzedAt;

        public QualityAnalysis() {}

        public QualityAnalysis(String analysisId, String tenantId, String entityType, String entityId, String analysisType) {
            this.analysisId = analysisId;
            this.tenantId = tenantId;
            this.entityType = entityType;
            this.entityId = entityId;
            this.analysisType = analysisType;
            this.analyzedAt = LocalDateTime.now();
            this.defects = new ArrayList<>();
            this.recommendations = new ArrayList<>();
            this.metrics = new HashMap<>();
        }

        // Getters and setters
        public String getAnalysisId() { return analysisId; }
        public void setAnalysisId(String analysisId) { this.analysisId = analysisId; }
        public String getTenantId() { return tenantId; }
        public void setTenantId(String tenantId) { this.tenantId = tenantId; }
        public String getEntityType() { return entityType; }
        public void setEntityType(String entityType) { this.entityType = entityType; }
        public String getEntityId() { return entityId; }
        public void setEntityId(String entityId) { this.entityId = entityId; }
        public String getAnalysisType() { return analysisType; }
        public void setAnalysisType(String analysisType) { this.analysisType = analysisType; }
        public BigDecimal getQualityScore() { return qualityScore; }
        public void setQualityScore(BigDecimal qualityScore) { this.qualityScore = qualityScore; }
        public String getQualityGrade() { return qualityGrade; }
        public void setQualityGrade(String qualityGrade) { this.qualityGrade = qualityGrade; }
        public List<String> getDefects() { return defects; }
        public void setDefects(List<String> defects) { this.defects = defects; }
        public List<String> getRecommendations() { return recommendations; }
        public void setRecommendations(List<String> recommendations) { this.recommendations = recommendations; }
        public Map<String, Object> getMetrics() { return metrics; }
        public void setMetrics(Map<String, Object> metrics) { this.metrics = metrics; }
        public LocalDateTime getAnalyzedAt() { return analyzedAt; }
        public void setAnalyzedAt(LocalDateTime analyzedAt) { this.analyzedAt = analyzedAt; }
    }

    /**
     * Quality inspection record
     */
    public static class QualityInspection {
        private String id;
        private String entityType;
        private String entityId;
        private String inspectorId;
        private String inspectionType;
        private LocalDateTime inspectionDate;
        private String status; // PASSED, FAILED, CONDITIONAL
        private List<String> defects;
        private String notes;
        private Map<String, Object> measurements;
        private BigDecimal overallScore;

        public QualityInspection() {}

        public QualityInspection(String id, String entityType, String entityId, String inspectorId, String inspectionType) {
            this.id = id;
            this.entityType = entityType;
            this.entityId = entityId;
            this.inspectorId = inspectorId;
            this.inspectionType = inspectionType;
            this.inspectionDate = LocalDateTime.now();
            this.defects = new ArrayList<>();
            this.measurements = new HashMap<>();
        }

        // Getters and setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getEntityType() { return entityType; }
        public void setEntityType(String entityType) { this.entityType = entityType; }
        public String getEntityId() { return entityId; }
        public void setEntityId(String entityId) { this.entityId = entityId; }
        public String getInspectorId() { return inspectorId; }
        public void setInspectorId(String inspectorId) { this.inspectorId = inspectorId; }
        public String getInspectionType() { return inspectionType; }
        public void setInspectionType(String inspectionType) { this.inspectionType = inspectionType; }
        public LocalDateTime getInspectionDate() { return inspectionDate; }
        public void setInspectionDate(LocalDateTime inspectionDate) { this.inspectionDate = inspectionDate; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public List<String> getDefects() { return defects; }
        public void setDefects(List<String> defects) { this.defects = defects; }
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
        public Map<String, Object> getMeasurements() { return measurements; }
        public void setMeasurements(Map<String, Object> measurements) { this.measurements = measurements; }
        public BigDecimal getOverallScore() { return overallScore; }
        public void setOverallScore(BigDecimal overallScore) { this.overallScore = overallScore; }
    }

    /**
     * Perform comprehensive quality analysis
     */
    public QualityAnalysis performQualityAnalysis(String tenantId, String entityType, String entityId, Map<String, Object> qualityData) {
        String analysisId = UUID.randomUUID().toString();
        String cacheKey = tenantId + "_" + entityType + "_" + entityId + "_QUALITY";
        
        if (qualityCache.containsKey(cacheKey)) {
            return qualityCache.get(cacheKey);
        }

        QualityAnalysis analysis = new QualityAnalysis(analysisId, tenantId, entityType, entityId, "COMPREHENSIVE");

        try {
            // Perform quality assessment
            QualityAssessmentResult assessment = assessQuality(qualityData);
            
            // Set analysis results
            analysis.setQualityScore(assessment.getQualityScore());
            analysis.setQualityGrade(assessment.getQualityGrade());
            analysis.setDefects(assessment.getDefects());
            analysis.setRecommendations(assessment.getRecommendations());
            analysis.setMetrics(assessment.getMetrics());
            
            // Cache the analysis
            qualityCache.put(cacheKey, analysis);
            
            log.info("Quality analysis completed for {} {} in tenant: {}", entityType, entityId, tenantId);
            
        } catch (Exception e) {
            log.error("Quality analysis failed for {} {} in tenant: {}", entityType, entityId, tenantId, e);
            analysis.setDefects(List.of("Analysis failed: " + e.getMessage()));
        }

        return analysis;
    }

    /**
     * Conduct quality inspection
     */
    public QualityInspection conductInspection(String entityType, String entityId, String inspectorId, String inspectionType, Map<String, Object> inspectionData) {
        QualityInspection inspection = new QualityInspection(
            UUID.randomUUID().toString(), entityType, entityId, inspectorId, inspectionType
        );

        try {
            // Simulate inspection process
            InspectionResult result = simulateInspection(inspectionData);
            
            inspection.setStatus(result.getStatus());
            inspection.setDefects(result.getDefects());
            inspection.setOverallScore(result.getScore());
            inspection.setNotes(result.getNotes());
            inspection.setMeasurements(result.getMeasurements());
            
            log.info("Quality inspection completed for {} {} by inspector: {}", entityType, entityId, inspectorId);
            
        } catch (Exception e) {
            log.error("Quality inspection failed for {} {} by inspector: {}", entityType, entityId, inspectorId, e);
            inspection.setStatus("FAILED");
            inspection.setNotes("Inspection failed: " + e.getMessage());
        }

        return inspection;
    }

    /**
     * Analyze quality trends and patterns
     */
    public Map<String, Object> analyzeQualityTrends(String tenantId, String entityType, LocalDateTime startDate, LocalDateTime endDate) {
        List<String> trends = new ArrayList<>();
        List<String> recommendations = new ArrayList<>();
        Map<String, Object> metrics = new HashMap<>();

        try {
            // Simulate quality trend data
            List<BigDecimal> qualityScores = generateQualityTrendData(startDate, endDate);
            
            // Calculate trend statistics
            BigDecimal averageScore = calculateAverage(qualityScores);
            BigDecimal trendSlope = calculateTrendSlope(qualityScores);
            BigDecimal standardDeviation = calculateStandardDeviation(qualityScores, averageScore);
            
            // Identify trends
            if (trendSlope.compareTo(BigDecimal.valueOf(0.01)) > 0) {
                trends.add("Quality scores are trending upward - positive improvement trend");
            } else if (trendSlope.compareTo(BigDecimal.valueOf(-0.01)) < 0) {
                trends.add("Quality scores are trending downward - requires attention");
            } else {
                trends.add("Quality scores are stable - consistent performance");
            }
            
            if (standardDeviation.compareTo(BigDecimal.valueOf(5)) > 0) {
                trends.add("High variability in quality scores - inconsistent performance");
                recommendations.add("Implement standardized quality procedures");
                recommendations.add("Provide additional training for quality inspectors");
            }
            
            if (averageScore.compareTo(BigDecimal.valueOf(85)) < 0) {
                trends.add("Average quality score below target threshold");
                recommendations.add("Review and update quality standards");
                recommendations.add("Implement root cause analysis for quality issues");
            }
            
            // Set metrics
            metrics.put("averageScore", averageScore);
            metrics.put("trendSlope", trendSlope);
            metrics.put("standardDeviation", standardDeviation);
            metrics.put("totalInspections", qualityScores.size());
            metrics.put("startDate", startDate);
            metrics.put("endDate", endDate);
            
        } catch (Exception e) {
            log.error("Quality trend analysis failed for tenant: {}", tenantId, e);
            trends.add("Trend analysis failed: " + e.getMessage());
        }

        return Map.of(
            "trends", trends,
            "recommendations", recommendations,
            "metrics", metrics,
            "analysisDate", LocalDateTime.now(),
            "tenantId", tenantId,
            "entityType", entityType
        );
    }

    /**
     * Generate quality compliance report
     */
    public Map<String, Object> generateComplianceReport(String tenantId, String complianceStandard, LocalDateTime reportDate) {
        List<String> complianceIssues = new ArrayList<>();
        List<String> correctiveActions = new ArrayList<>();
        Map<String, Object> metrics = new HashMap<>();

        try {
            // Simulate compliance assessment
            ComplianceAssessmentResult assessment = assessCompliance(complianceStandard);
            
            complianceIssues.addAll(assessment.getIssues());
            correctiveActions.addAll(assessment.getCorrectiveActions());
            
            // Calculate compliance metrics
            BigDecimal complianceScore = assessment.getComplianceScore();
            String complianceStatus = assessComplianceStatus(complianceScore);
            
            metrics.put("complianceScore", complianceScore);
            metrics.put("complianceStatus", complianceStatus);
            metrics.put("totalRequirements", assessment.getTotalRequirements());
            metrics.put("compliantRequirements", assessment.getCompliantRequirements());
            metrics.put("nonCompliantRequirements", assessment.getNonCompliantRequirements());
            metrics.put("complianceStandard", complianceStandard);
            metrics.put("reportDate", reportDate);
            
            // Generate recommendations based on compliance status
            if (complianceScore.compareTo(BigDecimal.valueOf(90)) < 0) {
                correctiveActions.add("Implement immediate corrective actions for non-compliant areas");
                correctiveActions.add("Schedule follow-up compliance audit within 30 days");
            }
            
            if (complianceScore.compareTo(BigDecimal.valueOf(95)) >= 0) {
                correctiveActions.add("Maintain current compliance levels and continue monitoring");
                correctiveActions.add("Consider implementing best practices for continuous improvement");
            }
            
        } catch (Exception e) {
            log.error("Compliance report generation failed for tenant: {}", tenantId, e);
            complianceIssues.add("Compliance assessment failed: " + e.getMessage());
        }

        return Map.of(
            "complianceIssues", complianceIssues,
            "correctiveActions", correctiveActions,
            "metrics", metrics,
            "reportDate", LocalDateTime.now(),
            "tenantId", tenantId
        );
    }

    /**
     * Perform defect analysis and root cause identification
     */
    public Map<String, Object> analyzeDefects(String tenantId, List<QualityInspection> inspections) {
        List<String> defectPatterns = new ArrayList<>();
        List<String> rootCauses = new ArrayList<>();
        List<String> preventiveActions = new ArrayList<>();
        Map<String, Object> metrics = new HashMap<>();

        try {
            if (inspections == null || inspections.isEmpty()) {
                return Map.of("error", "No inspections provided for defect analysis");
            }

            // Analyze defect patterns
            Map<String, Integer> defectFrequency = new HashMap<>();
            Map<String, List<String>> defectByEntity = new HashMap<>();
            
            for (QualityInspection inspection : inspections) {
                if ("FAILED".equals(inspection.getStatus()) || "CONDITIONAL".equals(inspection.getStatus())) {
                    for (String defect : inspection.getDefects()) {
                        defectFrequency.merge(defect, 1, Integer::sum);
                        
                        defectByEntity.computeIfAbsent(defect, k -> new ArrayList<>())
                            .add(inspection.getEntityId());
                    }
                }
            }
            
            // Identify most common defects
            List<Map.Entry<String, Integer>> sortedDefects = defectFrequency.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(5)
                .toList();
            
            for (Map.Entry<String, Integer> entry : sortedDefects) {
                defectPatterns.add("Defect: " + entry.getKey() + " (Frequency: " + entry.getValue() + ")");
            }
            
            // Identify root causes
            rootCauses.add("Insufficient quality control procedures");
            rootCauses.add("Lack of standardized inspection criteria");
            rootCauses.add("Inadequate training for quality inspectors");
            rootCauses.add("Poor supplier quality management");
            rootCauses.add("Inconsistent measurement standards");
            
            // Generate preventive actions
            preventiveActions.add("Implement comprehensive quality control procedures");
            preventiveActions.add("Develop standardized inspection checklists");
            preventiveActions.add("Provide regular training for quality inspectors");
            preventiveActions.add("Establish supplier quality requirements and monitoring");
            preventiveActions.add("Implement statistical process control");
            
            // Set metrics
            metrics.put("totalInspections", inspections.size());
            metrics.put("failedInspections", inspections.stream().filter(i -> "FAILED".equals(i.getStatus())).count());
            metrics.put("conditionalInspections", inspections.stream().filter(i -> "CONDITIONAL".equals(i.getStatus())).count());
            metrics.put("defectFrequency", defectFrequency);
            metrics.put("topDefects", sortedDefects);
            
        } catch (Exception e) {
            log.error("Defect analysis failed for tenant: {}", tenantId, e);
            defectPatterns.add("Defect analysis failed: " + e.getMessage());
        }

        return Map.of(
            "defectPatterns", defectPatterns,
            "rootCauses", rootCauses,
            "preventiveActions", preventiveActions,
            "metrics", metrics,
            "analysisDate", LocalDateTime.now(),
            "tenantId", tenantId
        );
    }

    // Private helper methods

    private QualityAssessmentResult assessQuality(Map<String, Object> qualityData) {
        List<String> defects = new ArrayList<>();
        List<String> recommendations = new ArrayList<>();
        Map<String, Object> metrics = new HashMap<>();
        
        // Simulate quality assessment
        BigDecimal qualityScore = BigDecimal.valueOf(70 + random.nextDouble() * 25); // 70-95 range
        
        // Generate defects based on score
        if (qualityScore.compareTo(BigDecimal.valueOf(80)) < 0) {
            defects.add("Dimensional accuracy below tolerance");
            defects.add("Surface finish not meeting specifications");
            defects.add("Material properties out of range");
        }
        
        if (qualityScore.compareTo(BigDecimal.valueOf(90)) < 0) {
            defects.add("Minor cosmetic imperfections");
            defects.add("Packaging quality issues");
        }
        
        // Generate recommendations
        if (qualityScore.compareTo(BigDecimal.valueOf(85)) < 0) {
            recommendations.add("Implement stricter quality control measures");
            recommendations.add("Review and update quality standards");
            recommendations.add("Provide additional training for production staff");
        }
        
        recommendations.add("Establish regular quality audits");
        recommendations.add("Implement continuous improvement processes");
        
        // Set metrics
        metrics.put("inspectionDate", LocalDateTime.now());
        metrics.put("inspectorId", "AUTO_SYSTEM");
        metrics.put("qualityParameters", qualityData.keySet().size());
        
        String qualityGrade = assessQualityGrade(qualityScore);
        
        return new QualityAssessmentResult(qualityScore, qualityGrade, defects, recommendations, metrics);
    }

    private static class QualityAssessmentResult {
        private final BigDecimal qualityScore;
        private final String qualityGrade;
        private final List<String> defects;
        private final List<String> recommendations;
        private final Map<String, Object> metrics;

        public QualityAssessmentResult(BigDecimal qualityScore, String qualityGrade, 
                                    List<String> defects, List<String> recommendations, Map<String, Object> metrics) {
            this.qualityScore = qualityScore;
            this.qualityGrade = qualityGrade;
            this.defects = defects;
            this.recommendations = recommendations;
            this.metrics = metrics;
        }

        public BigDecimal getQualityScore() { return qualityScore; }
        public String getQualityGrade() { return qualityGrade; }
        public List<String> getDefects() { return defects; }
        public List<String> getRecommendations() { return recommendations; }
        public Map<String, Object> getMetrics() { return metrics; }
    }

    private String assessQualityGrade(BigDecimal score) {
        if (score.compareTo(BigDecimal.valueOf(95)) >= 0) return "A+";
        if (score.compareTo(BigDecimal.valueOf(90)) >= 0) return "A";
        if (score.compareTo(BigDecimal.valueOf(85)) >= 0) return "B+";
        if (score.compareTo(BigDecimal.valueOf(80)) >= 0) return "B";
        if (score.compareTo(BigDecimal.valueOf(75)) >= 0) return "C+";
        if (score.compareTo(BigDecimal.valueOf(70)) >= 0) return "C";
        return "D";
    }

    private InspectionResult simulateInspection(Map<String, Object> inspectionData) {
        // Simulate inspection results
        String status = random.nextDouble() > 0.2 ? "PASSED" : (random.nextDouble() > 0.5 ? "CONDITIONAL" : "FAILED");
        BigDecimal score = BigDecimal.valueOf(70 + random.nextDouble() * 25);
        
        List<String> defects = new ArrayList<>();
        if (!"PASSED".equals(status)) {
            defects.add("Minor quality issue detected");
            if ("FAILED".equals(status)) {
                defects.add("Major quality issue requiring immediate attention");
            }
        }
        
        String notes = "Automated inspection completed successfully";
        if (!"PASSED".equals(status)) {
            notes += ". Quality issues identified and documented.";
        }
        
        Map<String, Object> measurements = new HashMap<>();
        measurements.put("temperature", 25.5 + random.nextDouble() * 2);
        measurements.put("humidity", 45 + random.nextDouble() * 10);
        measurements.put("pressure", 101.3 + random.nextDouble() * 2);
        
        return new InspectionResult(status, defects, score, notes, measurements);
    }

    private static class InspectionResult {
        private final String status;
        private final List<String> defects;
        private final BigDecimal score;
        private final String notes;
        private final Map<String, Object> measurements;

        public InspectionResult(String status, List<String> defects, BigDecimal score, String notes, Map<String, Object> measurements) {
            this.status = status;
            this.defects = defects;
            this.score = score;
            this.notes = notes;
            this.measurements = measurements;
        }

        public String getStatus() { return status; }
        public List<String> getDefects() { return defects; }
        public BigDecimal getScore() { return score; }
        public String getNotes() { return notes; }
        public Map<String, Object> getMeasurements() { return measurements; }
    }

    private List<BigDecimal> generateQualityTrendData(LocalDateTime startDate, LocalDateTime endDate) {
        List<BigDecimal> scores = new ArrayList<>();
        long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate);
        
        for (int i = 0; i < Math.min(daysBetween, 30); i++) { // Limit to 30 data points
            // Simulate trend with some variation
            double baseScore = 80.0 + (i * 0.5); // Gradual improvement
            double variation = -2.0 + random.nextDouble() * 4.0; // ±2 variation
            double score = Math.max(70.0, Math.min(95.0, baseScore + variation));
            scores.add(BigDecimal.valueOf(score).setScale(2, RoundingMode.HALF_UP));
        }
        
        return scores;
    }

    private BigDecimal calculateAverage(List<BigDecimal> values) {
        if (values.isEmpty()) return BigDecimal.ZERO;
        BigDecimal sum = values.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(values.size()), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateTrendSlope(List<BigDecimal> values) {
        if (values.size() < 2) return BigDecimal.ZERO;
        
        BigDecimal firstValue = values.get(0);
        BigDecimal lastValue = values.get(values.size() - 1);
        BigDecimal periods = BigDecimal.valueOf(values.size() - 1);
        
        return lastValue.subtract(firstValue).divide(periods, 4, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateStandardDeviation(List<BigDecimal> values, BigDecimal mean) {
        if (values.size() < 2) return BigDecimal.ZERO;
        
        BigDecimal sumOfSquares = values.stream()
                .map(val -> val.subtract(mean).pow(2))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal variance = sumOfSquares.divide(BigDecimal.valueOf(values.size()), 4, RoundingMode.HALF_UP);
        return BigDecimal.valueOf(Math.sqrt(variance.doubleValue())).setScale(4, RoundingMode.HALF_UP);
    }

    private ComplianceAssessmentResult assessCompliance(String complianceStandard) {
        // Simulate compliance assessment
        int totalRequirements = 25 + random.nextInt(15); // 25-40 requirements
        int compliantRequirements = 20 + random.nextInt(totalRequirements - 20); // At least 20 compliant
        int nonCompliantRequirements = totalRequirements - compliantRequirements;
        
        BigDecimal complianceScore = BigDecimal.valueOf(compliantRequirements)
                .divide(BigDecimal.valueOf(totalRequirements), 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
        
        List<String> issues = new ArrayList<>();
        List<String> correctiveActions = new ArrayList<>();
        
        if (nonCompliantRequirements > 0) {
            issues.add("Documentation not up to date");
            issues.add("Training records incomplete");
            issues.add("Quality procedures not followed consistently");
        }
        
        correctiveActions.add("Update all documentation to current standards");
        correctiveActions.add("Complete missing training records");
        correctiveActions.add("Implement quality procedure monitoring");
        
        return new ComplianceAssessmentResult(complianceScore, totalRequirements, 
                compliantRequirements, nonCompliantRequirements, issues, correctiveActions);
    }

    private static class ComplianceAssessmentResult {
        private final BigDecimal complianceScore;
        private final int totalRequirements;
        private final int compliantRequirements;
        private final int nonCompliantRequirements;
        private final List<String> issues;
        private final List<String> correctiveActions;

        public ComplianceAssessmentResult(BigDecimal complianceScore, int totalRequirements, 
                                       int compliantRequirements, int nonCompliantRequirements,
                                       List<String> issues, List<String> correctiveActions) {
            this.complianceScore = complianceScore;
            this.totalRequirements = totalRequirements;
            this.compliantRequirements = compliantRequirements;
            this.nonCompliantRequirements = nonCompliantRequirements;
            this.issues = issues;
            this.correctiveActions = correctiveActions;
        }

        public BigDecimal getComplianceScore() { return complianceScore; }
        public int getTotalRequirements() { return totalRequirements; }
        public int getCompliantRequirements() { return compliantRequirements; }
        public int getNonCompliantRequirements() { return nonCompliantRequirements; }
        public List<String> getIssues() { return issues; }
        public List<String> getCorrectiveActions() { return correctiveActions; }
    }

    private String assessComplianceStatus(BigDecimal complianceScore) {
        if (complianceScore.compareTo(BigDecimal.valueOf(95)) >= 0) return "EXCELLENT";
        if (complianceScore.compareTo(BigDecimal.valueOf(85)) >= 0) return "GOOD";
        if (complianceScore.compareTo(BigDecimal.valueOf(75)) >= 0) return "ACCEPTABLE";
        if (complianceScore.compareTo(BigDecimal.valueOf(65)) >= 0) return "NEEDS_IMPROVEMENT";
        return "CRITICAL";
    }

    /**
     * Clear quality cache for a tenant
     */
    public void clearQualityCache(String tenantId) {
        qualityCache.entrySet().removeIf(entry -> entry.getKey().startsWith(tenantId + "_"));
        log.info("Cleared quality cache for tenant: {}", tenantId);
    }

    /**
     * Get cache statistics
     */
    public Map<String, Object> getCacheStats() {
        return Map.of(
            "totalCacheEntries", qualityCache.size(),
            "cacheSize", qualityCache.values().stream()
                    .mapToInt(obj -> obj.toString().length())
                    .sum(),
            "lastCleared", LocalDateTime.now()
        );
    }
}


