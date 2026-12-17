package com.cyberguard.service;

import com.cyberguard.model.Alert;
import com.cyberguard.model.AlertStatus;
import com.cyberguard.model.LogRecord;
import com.cyberguard.model.ReportSummary;
import com.cyberguard.model.ReportSummary.ProtocolStats;
import com.cyberguard.model.ReportSummary.TrendBucket;
import com.cyberguard.model.ThreatSeverity;
import com.cyberguard.repository.AlertRepository;
import com.cyberguard.repository.LogRepository;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Generates real-time cybersecurity analytics from stored logs and alerts
 * using Java 8+ Stream API, Lambda Expressions, and Collectors.
 */
public class ReportService {
    private static final DateTimeFormatter BUCKET_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private final LogRepository logRepository;
    private final AlertRepository alertRepository;

    public ReportService(LogRepository logRepository, AlertRepository alertRepository) {
        this.logRepository = logRepository;
        this.alertRepository = alertRepository;
    }

    public ReportSummary generateSummary() {
        List<LogRecord> logs = logRepository.findAllLogs();
        List<Alert> alerts = alertRepository.findAllAlerts();

        long totalLogs = logs.size();
        long simulatedEvents = logs.stream().filter(LogRecord::isSimulated).count();
        long realEvents = totalLogs - simulatedEvents;
        long totalBytes = logs.stream().mapToLong(LogRecord::getBytesTransferred).sum();
        long uniqueIps = logs.stream().map(LogRecord::getSourceIp).distinct().count();

        long totalAlerts = alerts.size();
        long resolvedAlerts = alerts.stream().filter(a -> a.getStatus() == AlertStatus.RESOLVED).count();
        long investigatingAlerts = alerts.stream().filter(a -> a.getStatus() == AlertStatus.INVESTIGATING).count();
        long unresolvedAlerts = totalAlerts - resolvedAlerts;
        long criticalAlerts = alerts.stream().filter(a -> a.getSeverity() == ThreatSeverity.CRITICAL).count();

        Map<String, Long> rawBySeverity = alerts.stream()
            .collect(Collectors.groupingBy(a -> a.getSeverity().name(), Collectors.counting()));
        Map<String, Long> alertsBySeverity = new LinkedHashMap<>();
        for (ThreatSeverity sev : ThreatSeverity.values()) {
            alertsBySeverity.put(sev.name(), rawBySeverity.getOrDefault(sev.name(), 0L));
        }

        Map<String, Long> alertsByCategory = alerts.stream()
            .collect(Collectors.groupingBy(Alert::getThreatCategory, Collectors.counting()))
            .entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                .thenComparing(Map.Entry.comparingByKey()))
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));

        List<Map.Entry<String, Long>> topSuspiciousIps = alerts.stream()
            .collect(Collectors.groupingBy(Alert::getSourceIp, Collectors.counting()))
            .entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                .thenComparing(Map.Entry.comparingByKey()))
            .limit(10)
            .collect(Collectors.toList());

        List<ProtocolStats> protocolStats = logs.stream()
            .collect(Collectors.groupingBy(LogRecord::getProtocol, TreeMap::new, Collectors.toList()))
            .entrySet().stream()
            .map(entry -> {
                List<LogRecord> protoLogs = entry.getValue();
                long count = protoLogs.size();
                long bytes = protoLogs.stream().mapToLong(LogRecord::getBytesTransferred).sum();
                long protoUniqueIps = protoLogs.stream().map(LogRecord::getSourceIp).distinct().count();
                return new ProtocolStats(entry.getKey(), count, bytes, protoUniqueIps);
            })
            .sorted(Comparator.comparingLong(ProtocolStats::getRequestCount).reversed())
            .collect(Collectors.toList());

        Map<String, Long> activityCounts = logs.stream()
            .collect(Collectors.groupingBy(LogRecord::getActivityType, Collectors.counting()))
            .entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));

        List<TrendBucket> trafficTrend = buildTrafficTrend(logs);

        return new ReportSummary(
            totalLogs, realEvents, simulatedEvents, totalBytes, uniqueIps,
            totalAlerts, unresolvedAlerts, investigatingAlerts, resolvedAlerts, criticalAlerts,
            alertsBySeverity, alertsByCategory, topSuspiciousIps, protocolStats, activityCounts, trafficTrend
        );
    }

    /** Groups logs into ordered trend buckets (by timestamp minute or sequential chunks when all logs arrive in 1s). */
    private List<TrendBucket> buildTrafficTrend(List<LogRecord> logs) {
        if (logs.isEmpty()) return List.of();
        Map<String, List<LogRecord>> byMinute = logs.stream()
            .collect(Collectors.groupingBy(r -> r.getTimestamp().format(BUCKET_FMT), LinkedHashMap::new, Collectors.toList()));

        List<TrendBucket> buckets = new ArrayList<>();
        if (byMinute.size() >= 3) {
            List<Map.Entry<String, List<LogRecord>>> entries = new ArrayList<>(byMinute.entrySet());
            int start = Math.max(0, entries.size() - 8);
            for (int i = start; i < entries.size(); i++) {
                var e = entries.get(i);
                long susp = e.getValue().stream().filter(r -> !"ALLOW".equals(r.getTrafficStatus())).count();
                long bytes = e.getValue().stream().mapToLong(LogRecord::getBytesTransferred).sum();
                buckets.add(new TrendBucket(e.getKey(), e.getValue().size(), susp, bytes));
            }
            return buckets;
        }

        // Partition into up to 6 sequential windows when logs were bulk-ingested in the same minute
        int windowCount = Math.min(6, logs.size());
        int chunkSize = Math.max(1, (int) Math.ceil((double) logs.size() / windowCount));
        for (int i = 0; i < logs.size(); i += chunkSize) {
            List<LogRecord> slice = logs.subList(i, Math.min(i + chunkSize, logs.size()));
            long susp = slice.stream().filter(r -> !"ALLOW".equals(r.getTrafficStatus())).count();
            long bytes = slice.stream().mapToLong(LogRecord::getBytesTransferred).sum();
            String label = "#" + slice.get(0).getId() + "-" + slice.get(slice.size() - 1).getId();
            buckets.add(new TrendBucket(label, slice.size(), susp, bytes));
        }
        return buckets;
    }

    /** Exports a full summary report in CSV format. */
    public String exportReportCsv(ReportSummary summary, List<Alert> alerts) {
        StringBuilder sb = new StringBuilder();
        sb.append("Section,Metric,Value\n");
        sb.append("Summary,Total Events Analyzed,").append(summary.getTotalLogsAnalyzed()).append('\n');
        sb.append("Summary,Real Events,").append(summary.getRealEventsCount()).append('\n');
        sb.append("Summary,Simulated Events,").append(summary.getSimulatedEventsCount()).append('\n');
        sb.append("Summary,Total Alerts Generated,").append(summary.getTotalAlertsGenerated()).append('\n');
        sb.append("Summary,Unresolved Alerts,").append(summary.getUnresolvedAlerts()).append('\n');
        sb.append("Summary,Resolved Alerts,").append(summary.getResolvedAlerts()).append('\n');
        sb.append("Summary,Critical Alerts,").append(summary.getCriticalAlerts()).append('\n');
        for (var e : summary.getAlertsBySeverity().entrySet()) {
            sb.append("Severity,").append(e.getKey()).append(',').append(e.getValue()).append('\n');
        }
        for (var e : summary.getTopSuspiciousIps()) {
            sb.append("TopSuspiciousIP,").append(e.getKey()).append(',').append(e.getValue()).append('\n');
        }
        sb.append("\nAlertCode,DetectedAt,SourceIP,Category,Severity,RiskScore,Status,Description\n");
        for (Alert a : alerts) {
            sb.append(a.getFormattedAlertCode()).append(',')
              .append(a.getDetectionTimestamp()).append(',')
              .append(a.getSourceIp()).append(',')
              .append(csvEscape(a.getThreatCategory())).append(',')
              .append(a.getSeverity()).append(',')
              .append(a.getRiskScore()).append(',')
              .append(a.getStatus()).append(',')
              .append(csvEscape(a.getDescription())).append('\n');
        }
        return sb.toString();
    }

    private String csvEscape(String s) {
        if (s == null) return "\"\"";
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }
}
