package com.inventory.common.infrastructure.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@RequiredArgsConstructor
@Slf4j
public class PerformanceOptimizationService {
    
    private final Map<String, Object> queryCache = new ConcurrentHashMap<>();
    private final Map<String, Long> queryExecutionTimes = new ConcurrentHashMap<>();
    private final Map<String, Integer> queryHitCounts = new ConcurrentHashMap<>();
    private final Map<String, Object> performanceMetrics = new ConcurrentHashMap<>();
    
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);
    private final AtomicLong totalQueries = new AtomicLong(0);
    private final AtomicLong totalExecutionTime = new AtomicLong(0);
    private final AtomicInteger activeConnections = new AtomicInteger(0);
    private final AtomicInteger cacheHits = new AtomicInteger(0);
    private final AtomicInteger cacheMisses = new AtomicInteger(0);
    
    /**
     * Smart query caching with intelligent invalidation
     */
    public Object getCachedQuery(String cacheKey, String queryType) {
        cacheHits.incrementAndGet();
        queryHitCounts.merge(cacheKey, 1, Integer::sum);
        
        log.debug("Cache hit for query: {} (type: {})", cacheKey, queryType);
        return queryCache.get(cacheKey);
    }
    
    /**
     * Cache query result with metadata
     */
    public void cacheQueryResult(String cacheKey, Object result, String queryType, long executionTime) {
        Map<String, Object> cachedData = new HashMap<>();
        cachedData.put("result", result);
        cachedData.put("queryType", queryType);
        cachedData.put("executionTime", executionTime);
        cachedData.put("cachedAt", LocalDateTime.now());
        cachedData.put("hitCount", 0);
        
        queryCache.put(cacheKey, cachedData);
        queryExecutionTimes.put(cacheKey, executionTime);
        
        totalQueries.incrementAndGet();
        totalExecutionTime.addAndGet(executionTime);
        
        log.debug("Cached query result: {} (type: {}, execution time: {}ms)", 
                cacheKey, queryType, executionTime);
    }
    
    /**
     * Intelligent cache invalidation based on patterns
     */
    public void invalidateCacheByPattern(String pattern) {
        List<String> keysToRemove = new ArrayList<>();
        
        for (String key : queryCache.keySet()) {
            if (key.contains(pattern)) {
                keysToRemove.add(key);
            }
        }
        
        keysToRemove.forEach(key -> {
            queryCache.remove(key);
            queryExecutionTimes.remove(key);
            queryHitCounts.remove(key);
        });
        
        log.info("Invalidated {} cache entries matching pattern: {}", keysToRemove.size(), pattern);
    }
    
    /**
     * Query performance analysis and optimization recommendations
     */
    public Map<String, Object> analyzeQueryPerformance(String queryId, long executionTime) {
        Map<String, Object> analysis = new HashMap<>();
        
        // Performance categorization
        String performanceCategory;
        if (executionTime < 100) {
            performanceCategory = "EXCELLENT";
        } else if (executionTime < 500) {
            performanceCategory = "GOOD";
        } else if (executionTime < 1000) {
            performanceCategory = "ACCEPTABLE";
        } else {
            performanceCategory = "NEEDS_OPTIMIZATION";
        }
        
        // Optimization recommendations
        List<String> recommendations = new ArrayList<>();
        if (executionTime > 1000) {
            recommendations.add("Consider adding database indexes on frequently queried columns");
            recommendations.add("Review query structure for potential optimization");
            recommendations.add("Implement query result caching");
        }
        if (executionTime > 500) {
            recommendations.add("Consider pagination for large result sets");
            recommendations.add("Review database connection pooling settings");
        }
        
        analysis.put("queryId", queryId);
        analysis.put("executionTime", executionTime);
        analysis.put("performanceCategory", performanceCategory);
        analysis.put("recommendations", recommendations);
        analysis.put("analyzedAt", LocalDateTime.now());
        
        return analysis;
    }
    
    /**
     * Database connection pool optimization
     */
    public Map<String, Object> optimizeConnectionPool(
            int currentConnections, 
            int maxConnections, 
            double utilizationRate
    ) {
        Map<String, Object> optimization = new HashMap<>();
        
        int recommendedConnections = currentConnections;
        List<String> recommendations = new ArrayList<>();
        
        if (utilizationRate > 0.8) {
            // High utilization - consider increasing pool size
            recommendedConnections = Math.min(maxConnections, (int) (currentConnections * 1.2));
            recommendations.add("Increase connection pool size to handle high load");
            recommendations.add("Monitor connection wait times");
        } else if (utilizationRate < 0.3) {
            // Low utilization - consider reducing pool size
            recommendedConnections = Math.max(5, (int) (currentConnections * 0.8));
            recommendations.add("Reduce connection pool size to save resources");
            recommendations.add("Review connection timeout settings");
        }
        
        if (utilizationRate > 0.9) {
            recommendations.add("Implement connection pooling monitoring");
            recommendations.add("Consider read replicas for read-heavy operations");
        }
        
        optimization.put("currentConnections", currentConnections);
        optimization.put("recommendedConnections", recommendedConnections);
        optimization.put("utilizationRate", utilizationRate);
        optimization.put("recommendations", recommendations);
        optimization.put("optimizedAt", LocalDateTime.now());
        
        return optimization;
    }
    
    /**
     * Memory usage optimization
     */
    public Map<String, Object> optimizeMemoryUsage(
            long currentMemoryUsage, 
            long maxMemory, 
            double gcFrequency
    ) {
        Map<String, Object> optimization = new HashMap<>();
        
        double memoryUtilization = (double) currentMemoryUsage / maxMemory;
        List<String> recommendations = new ArrayList<>();
        
        if (memoryUtilization > 0.8) {
            recommendations.add("High memory usage detected - consider increasing heap size");
            recommendations.add("Review object lifecycle and implement proper cleanup");
            recommendations.add("Implement memory leak detection");
        }
        
        if (gcFrequency > 10) {
            recommendations.add("High garbage collection frequency - optimize object creation");
            recommendations.add("Review caching strategies and eviction policies");
            recommendations.add("Consider implementing object pooling for frequently created objects");
        }
        
        if (memoryUtilization < 0.3) {
            recommendations.add("Low memory utilization - consider reducing heap size");
            recommendations.add("Review memory allocation patterns");
        }
        
        optimization.put("currentMemoryUsage", currentMemoryUsage);
        optimization.put("maxMemory", maxMemory);
        optimization.put("memoryUtilization", memoryUtilization);
        optimization.put("gcFrequency", gcFrequency);
        recommendations.add("Implement memory monitoring and alerting");
        optimization.put("recommendations", recommendations);
        optimization.put("optimizedAt", LocalDateTime.now());
        
        return optimization;
    }
    
    /**
     * Start performance monitoring
     */
    public void startPerformanceMonitoring() {
        scheduler.scheduleAtFixedRate(this::collectPerformanceMetrics, 0, 30, TimeUnit.SECONDS);
        scheduler.scheduleAtFixedRate(this::cleanupOldMetrics, 0, 5, TimeUnit.MINUTES);
        
        log.info("Performance monitoring started");
    }
    
    /**
     * Collect real-time performance metrics
     */
    private void collectPerformanceMetrics() {
        try {
            Runtime runtime = Runtime.getRuntime();
            
            Map<String, Object> metrics = new HashMap<>();
            metrics.put("timestamp", LocalDateTime.now());
            metrics.put("totalMemory", runtime.totalMemory());
            metrics.put("freeMemory", runtime.freeMemory());
            metrics.put("usedMemory", runtime.totalMemory() - runtime.freeMemory());
            metrics.put("maxMemory", runtime.maxMemory());
            metrics.put("availableProcessors", runtime.availableProcessors());
            metrics.put("totalQueries", totalQueries.get());
            metrics.put("averageExecutionTime", totalQueries.get() > 0 ? 
                    totalExecutionTime.get() / totalQueries.get() : 0);
            metrics.put("cacheHits", cacheHits.get());
            metrics.put("cacheMisses", cacheMisses.get());
            metrics.put("cacheHitRate", cacheHits.get() + cacheMisses.get() > 0 ? 
                    (double) cacheHits.get() / (cacheHits.get() + cacheMisses.get()) : 0);
            metrics.put("activeConnections", activeConnections.get());
            
            performanceMetrics.put(LocalDateTime.now().toString(), metrics);
            
            // Log performance alerts
            if ((runtime.totalMemory() - runtime.freeMemory()) > runtime.maxMemory() * 0.8) {
                log.warn("High memory usage detected: {}%", 
                        Math.round((double) (runtime.totalMemory() - runtime.freeMemory()) / runtime.maxMemory() * 100));
            }
            
        } catch (Exception e) {
            log.error("Error collecting performance metrics", e);
        }
    }
    
    /**
     * Cleanup old performance metrics
     */
    private void cleanupOldMetrics() {
        try {
            LocalDateTime cutoff = LocalDateTime.now().minusHours(24);
            List<String> keysToRemove = new ArrayList<>();
            
            for (String key : performanceMetrics.keySet()) {
                try {
                    LocalDateTime timestamp = LocalDateTime.parse(key);
                    if (timestamp.isBefore(cutoff)) {
                        keysToRemove.add(key);
                    }
                } catch (Exception e) {
                    keysToRemove.add(key);
                }
            }
            
            keysToRemove.forEach(performanceMetrics::remove);
            
            if (!keysToRemove.isEmpty()) {
                log.debug("Cleaned up {} old performance metrics", keysToRemove.size());
            }
            
        } catch (Exception e) {
            log.error("Error cleaning up old performance metrics", e);
        }
    }
    
    /**
     * Get performance statistics
     */
    public Map<String, Object> getPerformanceStats() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalQueries", totalQueries.get());
        stats.put("totalExecutionTime", totalExecutionTime.get());
        stats.put("averageExecutionTime", totalQueries.get() > 0 ? 
                totalExecutionTime.get() / totalQueries.get() : 0);
        stats.put("cacheHits", cacheHits.get());
        stats.put("cacheMisses", cacheMisses.get());
        stats.put("cacheHitRate", cacheHits.get() + cacheMisses.get() > 0 ? 
                Math.round((double) cacheHits.get() / (cacheHits.get() + cacheMisses.get()) * 10000) / 100.0 : 0);
        stats.put("activeConnections", activeConnections.get());
        stats.put("cacheSize", queryCache.size());
        stats.put("performanceMetricsCount", performanceMetrics.size());
        stats.put("lastUpdated", LocalDateTime.now());
        
        return stats;
    }
    
    /**
     * Get query performance analysis
     */
    public Map<String, Object> getQueryPerformanceAnalysis() {
        Map<String, Object> analysis = new HashMap<>();
        
        // Top slow queries
        List<Map.Entry<String, Long>> slowQueries = queryExecutionTimes.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .toList();
        
        // Top hit queries
        List<Map.Entry<String, Integer>> hitQueries = queryHitCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(10)
                .toList();
        
        analysis.put("slowQueries", slowQueries);
        analysis.put("hitQueries", hitQueries);
        analysis.put("totalUniqueQueries", queryExecutionTimes.size());
        analysis.put("analyzedAt", LocalDateTime.now());
        
        return analysis;
    }
    
    /**
     * Update connection count
     */
    public void updateConnectionCount(int count) {
        activeConnections.set(count);
    }
    
    /**
     * Shutdown performance monitoring
     */
    public void shutdown() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(60, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
        
        log.info("Performance monitoring shutdown");
    }
}


