package com.cyberguard.model;

import java.util.List;
import java.util.Map;

/**
 * Data Transfer Object (DTO) holding Stream-computed analytics and SOC metrics.
 */
public class ReportSummary {
    private final long totalLogsAnalyzed;
    private final long realEventsCount;
    private final long simulatedEventsCount;
    private final long totalTrafficBytes;
    private final long totalUniqueIps;
    private final long totalAlertsGenerated;
    private final long unresolvedAlerts;
    private final long investigatingAlerts;
    private final long resolvedAlerts;
    private final long criticalAlerts;
    private final Map<String, Long> alertsBySeverity;
    private final Map<String, Long> alertsByCategory;
    private final List<Map.Entry<String, Long>> topSuspiciousIps;
    private final List<ProtocolStats> protocolStats;
    private final Map<String, Long> activityCounts;
    private final List<TrendBucket> trafficTrend;

    public ReportSummary(
            long totalLogsAnalyzed,
            long realEventsCount,
            long simulatedEventsCount,
            long totalTrafficBytes,
            long totalUniqueIps,
            long totalAlertsGenerated,
            long unresolvedAlerts,
            long investigatingAlerts,
            long resolvedAlerts,
            long criticalAlerts,
            Map<String, Long> alertsBySeverity,
            Map<String, Long> alertsByCategory,
            List<Map.Entry<String, Long>> topSuspiciousIps,
            List<ProtocolStats> protocolStats,
            Map<String, Long> activityCounts,
            List<TrendBucket> trafficTrend) {
        this.totalLogsAnalyzed = totalLogsAnalyzed;
        this.realEventsCount = realEventsCount;
        this.simulatedEventsCount = simulatedEventsCount;
        this.totalTrafficBytes = totalTrafficBytes;
        this.totalUniqueIps = totalUniqueIps;
        this.totalAlertsGenerated = totalAlertsGenerated;
        this.unresolvedAlerts = unresolvedAlerts;
        this.investigatingAlerts = investigatingAlerts;
        this.resolvedAlerts = resolvedAlerts;
        this.criticalAlerts = criticalAlerts;
        this.alertsBySeverity = alertsBySeverity;
        this.alertsByCategory = alertsByCategory;
        this.topSuspiciousIps = topSuspiciousIps;
        this.protocolStats = protocolStats;
        this.activityCounts = activityCounts;
        this.trafficTrend = trafficTrend;
    }

    public long getTotalLogsAnalyzed() { return totalLogsAnalyzed; }
    public long getRealEventsCount() { return realEventsCount; }
    public long getSimulatedEventsCount() { return simulatedEventsCount; }
    public long getTotalTrafficBytes() { return totalTrafficBytes; }
    public long getTotalUniqueIps() { return totalUniqueIps; }
    public long getTotalAlertsGenerated() { return totalAlertsGenerated; }
    public long getUnresolvedAlerts() { return unresolvedAlerts; }
    public long getInvestigatingAlerts() { return investigatingAlerts; }
    public long getResolvedAlerts() { return resolvedAlerts; }
    public long getCriticalAlerts() { return criticalAlerts; }
    public Map<String, Long> getAlertsBySeverity() { return alertsBySeverity; }
    public Map<String, Long> getAlertsByCategory() { return alertsByCategory; }
    public List<Map.Entry<String, Long>> getTopSuspiciousIps() { return topSuspiciousIps; }
    public List<ProtocolStats> getProtocolStats() { return protocolStats; }
    public Map<String, Long> getActivityCounts() { return activityCounts; }
    public List<TrendBucket> getTrafficTrend() { return trafficTrend; }

    /** Protocol-level traffic metrics computed via Stream Collectors. */
    public static class ProtocolStats {
        private final String protocol;
        private final long requestCount;
        private final long totalBytes;
        private final long uniqueIps;

        public ProtocolStats(String protocol, long requestCount, long totalBytes, long uniqueIps) {
            this.protocol = protocol;
            this.requestCount = requestCount;
            this.totalBytes = totalBytes;
            this.uniqueIps = uniqueIps;
        }

        public String getProtocol() { return protocol; }
        public long getRequestCount() { return requestCount; }
        public long getTotalBytes() { return totalBytes; }
        public long getUniqueIps() { return uniqueIps; }
    }

    /** Traffic trend point computed from actual log records. */
    public record TrendBucket(String label, long eventCount, long suspiciousCount, long totalBytes) {
    }
}
