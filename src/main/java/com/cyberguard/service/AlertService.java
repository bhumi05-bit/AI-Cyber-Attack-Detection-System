package com.cyberguard.service;

import com.cyberguard.model.Alert;
import com.cyberguard.model.AlertStatus;
import com.cyberguard.model.LogRecord;
import com.cyberguard.model.SocSettings;
import com.cyberguard.model.ThreatSeverity;
import com.cyberguard.repository.AlertRepository;
import com.cyberguard.repository.BlacklistRepository;
import com.cyberguard.repository.LogRepository;
import com.cyberguard.repository.SettingsRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Coordinates ThreatDetector scans, duplicate suppression, incident investigation updates,
 * and Stream-based filtering for Security Alerts & Attack History.
 */
public class AlertService {
    private final LogRepository logRepository;
    private final AlertRepository alertRepository;
    private final BlacklistRepository blacklistRepository;
    private final SettingsRepository settingsRepository;
    private final ThreatDetector detector;

    private final AtomicInteger totalScansRun = new AtomicInteger(0);
    private volatile LocalDateTime lastScanTimestamp = null;

    public AlertService(LogRepository logRepository, AlertRepository alertRepository, BlacklistRepository blacklistRepository) {
        this(logRepository, alertRepository, blacklistRepository, null, new DetectionEngine());
    }

    public AlertService(
            LogRepository logRepository,
            AlertRepository alertRepository,
            BlacklistRepository blacklistRepository,
            SettingsRepository settingsRepository) {
        this(logRepository, alertRepository, blacklistRepository, settingsRepository, new DetectionEngine());
    }

    public AlertService(
            LogRepository logRepository,
            AlertRepository alertRepository,
            BlacklistRepository blacklistRepository,
            SettingsRepository settingsRepository,
            ThreatDetector detector) {
        this.logRepository = logRepository;
        this.alertRepository = alertRepository;
        this.blacklistRepository = blacklistRepository;
        this.settingsRepository = settingsRepository;
        this.detector = detector;
    }

    /**
     * Runs the active ThreatDetector against persisted logs & blacklist.
     * Prevents duplicate open alerts for the same (threatCategory, sourceIp).
     */
    public synchronized int runDetection() {
        List<LogRecord> logs = logRepository.findAllLogs();
        Set<String> blacklist = blacklistRepository.findAllBlacklistedIps();
        SocSettings cfg = settingsRepository != null ? settingsRepository.loadSettings() : new SocSettings();
        List<Alert> candidates = detector.evaluate(logs, blacklist, cfg);
        List<Alert> existingAlerts = alertRepository.findAllAlerts();

        List<Alert> newAlerts = new ArrayList<>();
        for (Alert candidate : candidates) {
            boolean alreadyOpen = existingAlerts.stream().anyMatch(existing ->
                existing.getStatus().isOpen()
                    && existing.getThreatCategory().equals(candidate.getThreatCategory())
                    && existing.getSourceIp().equals(candidate.getSourceIp())
            );
            boolean alreadyQueued = newAlerts.stream().anyMatch(queued ->
                queued.getThreatCategory().equals(candidate.getThreatCategory())
                    && queued.getSourceIp().equals(candidate.getSourceIp())
            );
            if (!alreadyOpen && !alreadyQueued) {
                newAlerts.add(candidate);
            }
        }

        if (!newAlerts.isEmpty()) {
            alertRepository.saveAllAlerts(newAlerts);
        }
        totalScansRun.incrementAndGet();
        lastScanTimestamp = LocalDateTime.now();
        return newAlerts.size();
    }

    /** Evaluates current logs without deduplicating against saved alerts (for simulation inspection). */
    public List<Alert> previewDetection(List<LogRecord> logs) {
        Set<String> blacklist = blacklistRepository.findAllBlacklistedIps();
        SocSettings cfg = settingsRepository != null ? settingsRepository.loadSettings() : new SocSettings();
        return detector.evaluate(logs, blacklist, cfg);
    }

    public Optional<Alert> findAlertById(int alertId) {
        return alertRepository.findAlertById(alertId);
    }

    /** Returns all stored LogRecords matching the alert's source IP, newest first. */
    public List<LogRecord> getRelatedLogs(Alert alert) {
        if (alert == null) return List.of();
        return logRepository.findAllLogs().stream()
            .filter(r -> r.getSourceIp().equals(alert.getSourceIp()))
            .sorted(Comparator.comparingInt(LogRecord::getId).reversed())
            .collect(Collectors.toList());
    }

    /** Updates severity, status, assignee, and appends an audit timeline entry. */
    public synchronized boolean updateInvestigation(
            int alertId,
            String newSeverityRaw,
            String newStatusRaw,
            String assignedToRaw,
            String noteRaw,
            String actor) {
        Optional<Alert> opt = alertRepository.findAlertById(alertId);
        if (opt.isEmpty()) return false;

        Alert alert = opt.get();
        String who = (actor == null || actor.isBlank()) ? "admin" : actor.trim();
        ThreatSeverity newSev = ThreatSeverity.fromString(newSeverityRaw);
        AlertStatus newStatus = AlertStatus.fromString(newStatusRaw);
        String newAssignee = (assignedToRaw == null || assignedToRaw.isBlank()) ? "Unassigned" : assignedToRaw.trim();

        List<String> changes = new ArrayList<>();
        if (alert.getSeverity() != newSev) {
            changes.add("Severity changed " + alert.getSeverity() + " -> " + newSev);
            alert.setSeverity(newSev);
        }
        if (!newAssignee.equals(alert.getAssignedTo())) {
            changes.add("Assigned to " + newAssignee);
            alert.setAssignedTo(newAssignee);
        }
        if (alert.getStatus() != newStatus) {
            changes.add("Status moved " + alert.getStatus() + " -> " + newStatus);
            alert.setStatus(newStatus);
            if (newStatus == AlertStatus.RESOLVED) {
                alert.setResolvedTimestamp(LocalDateTime.now());
                alert.setResolvedBy(who);
            } else {
                alert.setResolvedTimestamp(null);
                alert.setResolvedBy(null);
            }
        }
        String note = noteRaw == null ? "" : noteRaw.trim();
        if (!note.isEmpty()) {
            alert.setInvestigationNotes(note);
            changes.add("Note: " + note);
        }
        if (!changes.isEmpty()) {
            alert.addHistoryEntry(who, String.join(" | ", changes));
            alertRepository.updateAlert(alert);
        }
        return true;
    }

    public synchronized boolean resolveAlert(int alertId, String adminUsername) {
        Optional<Alert> opt = alertRepository.findAlertById(alertId);
        if (opt.isEmpty()) return false;
        Alert alert = opt.get();
        if (alert.getStatus() == AlertStatus.RESOLVED) return false;
        String who = (adminUsername == null || adminUsername.isBlank()) ? "admin" : adminUsername;
        alert.setStatus(AlertStatus.RESOLVED);
        alert.setResolvedTimestamp(LocalDateTime.now());
        alert.setResolvedBy(who);
        alert.addHistoryEntry(who, "Incident marked as RESOLVED.");
        alertRepository.updateAlert(alert);
        return true;
    }

    public synchronized int resolveAllActive(String adminUsername) {
        List<Alert> active = alertRepository.findAllAlerts().stream()
            .filter(a -> a.getStatus().isOpen())
            .collect(Collectors.toList());
        int count = 0;
        LocalDateTime now = LocalDateTime.now();
        String actor = (adminUsername == null || adminUsername.isBlank()) ? "admin" : adminUsername;
        for (Alert alert : active) {
            alert.setStatus(AlertStatus.RESOLVED);
            alert.setResolvedTimestamp(now);
            alert.setResolvedBy(actor);
            alert.addHistoryEntry(actor, "Bulk-resolved via Security Alerts console.");
            alertRepository.updateAlert(alert);
            count++;
        }
        return count;
    }

    public List<Alert> getAllAlertsNewestFirst() {
        return alertRepository.findAllAlerts().stream()
            .sorted(Comparator.comparingInt(Alert::getId).reversed())
            .collect(Collectors.toList());
    }

    public List<Alert> filterAlerts(String statusFilter, String severityFilter, String categoryFilter, String query) {
        return filterAlerts(statusFilter, severityFilter, categoryFilter, query, "", "");
    }

    public List<Alert> filterAlerts(
            String statusFilter,
            String severityFilter,
            String categoryFilter,
            String query,
            String fromDateRaw,
            String toDateRaw) {
        String st = statusFilter == null ? "ALL" : statusFilter.trim().toUpperCase();
        String sev = severityFilter == null ? "ALL" : severityFilter.trim().toUpperCase();
        String cat = categoryFilter == null ? "ALL" : categoryFilter.trim();
        String q = query == null ? "" : query.trim().toLowerCase();
        LocalDate fromDate = parseDateSafe(fromDateRaw);
        LocalDate toDate = parseDateSafe(toDateRaw);

        return alertRepository.findAllAlerts().stream()
            .filter(a -> {
                if ("ALL".equals(st)) return true;
                if ("OPEN".equals(st)) return a.getStatus().isOpen();
                return a.getStatus().name().equals(st);
            })
            .filter(a -> "ALL".equals(sev) || a.getSeverity().name().equals(sev))
            .filter(a -> "ALL".equalsIgnoreCase(cat) || a.getThreatCategory().equalsIgnoreCase(cat))
            .filter(a -> fromDate == null || !a.getDetectionTimestamp().toLocalDate().isBefore(fromDate))
            .filter(a -> toDate == null || !a.getDetectionTimestamp().toLocalDate().isAfter(toDate))
            .filter(a -> q.isEmpty()
                || a.getSourceIp().toLowerCase().contains(q)
                || a.getThreatCategory().toLowerCase().contains(q)
                || a.getDescription().toLowerCase().contains(q)
                || a.getFormattedAlertCode().toLowerCase().contains(q))
            .sorted(Comparator.comparingInt(Alert::getId).reversed())
            .collect(Collectors.toList());
    }

    private LocalDate parseDateSafe(String raw) {
        if (raw == null || raw.isBlank()) return null;
        try {
            return LocalDate.parse(raw.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /** Returns all alerts associated with a specific IP address, newest first. */
    public List<Alert> getAlertsForIp(String ip) {
        if (ip == null || ip.isBlank()) return List.of();
        String target = ip.trim();
        return alertRepository.findAllAlerts().stream()
            .filter(a -> a.getSourceIp().equals(target))
            .sorted(Comparator.comparingInt(Alert::getId).reversed())
            .collect(Collectors.toList());
    }

    /** Returns all logs associated with a specific IP address, newest first. */
    public List<LogRecord> getLogsForIp(String ip) {
        if (ip == null || ip.isBlank()) return List.of();
        String target = ip.trim();
        return logRepository.findAllLogs().stream()
            .filter(r -> r.getSourceIp().equals(target))
            .sorted(Comparator.comparingInt(LogRecord::getId).reversed())
            .collect(Collectors.toList());
    }

    /** Builds an IP Investigation dossier summary from persisted logs and alerts. */
    public IpProfile buildIpProfile(String ip) {
        List<LogRecord> ipLogs = getLogsForIp(ip);
        List<Alert> ipAlerts = getAlertsForIp(ip);
        Set<Integer> ports = ipLogs.stream().map(LogRecord::getDestinationPort).collect(Collectors.toCollection(TreeSet::new));
        long failedLogins = ipLogs.stream().filter(r -> "LOGIN_FAILED".equals(r.getActivityType())).count();
        long totalBytes = ipLogs.stream().mapToLong(LogRecord::getBytesTransferred).sum();
        int maxRisk = ipAlerts.stream().mapToInt(Alert::getRiskScore).max().orElse(0);
        return new IpProfile(ip, ipLogs.size(), failedLogins, totalBytes, ports, ipAlerts.size(), maxRisk);
    }

    public record IpProfile(
        String ip,
        long totalRequests,
        long failedLogins,
        long totalBytes,
        Set<Integer> uniquePorts,
        long alertCount,
        int maxRiskScore
    ) {
    }

    public List<String> getDistinctCategories() {
        return alertRepository.findAllAlerts().stream()
            .map(Alert::getThreatCategory)
            .distinct()
            .sorted()
            .collect(Collectors.toList());
    }

    public long countActiveAlerts() {
        return alertRepository.findAllAlerts().stream().filter(a -> a.getStatus().isOpen()).count();
    }

    public long countActiveCriticalThreats() {
        return alertRepository.findAllAlerts().stream()
            .filter(a -> a.getStatus().isOpen() && a.getSeverity() == ThreatSeverity.CRITICAL)
            .count();
    }

    public long countActiveHighOrCriticalThreats() {
        return alertRepository.findAllAlerts().stream()
            .filter(a -> a.getStatus().isOpen()
                && (a.getSeverity() == ThreatSeverity.CRITICAL || a.getSeverity() == ThreatSeverity.HIGH))
            .count();
    }

    public long countResolvedAlerts() {
        return alertRepository.findAllAlerts().stream().filter(a -> a.getStatus() == AlertStatus.RESOLVED).count();
    }

    public int getTotalScansRun() { return totalScansRun.get(); }
    public LocalDateTime getLastScanTimestamp() { return lastScanTimestamp; }
    public String getDetectorEngineName() { return detector.getEngineName(); }
    public void clearAllAlerts() { alertRepository.clearAllAlerts(); }
}
