package com.cyberguard.service;

import com.cyberguard.model.Alert;
import com.cyberguard.model.ThreatIntelRecord;
import com.cyberguard.model.ThreatSeverity;
import com.cyberguard.repository.AlertRepository;
import com.cyberguard.repository.BlacklistRepository;
import com.cyberguard.repository.ThreatIntelRepository;
import com.cyberguard.util.ValidationUtil;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Manages the local Threat Intelligence Centre IP reputation database and
 * correlates intelligence records with real alerts and blacklist entries.
 */
public class ThreatIntelService {
    private final ThreatIntelRepository intelRepository;
    private final AlertRepository alertRepository;
    private final BlacklistRepository blacklistRepository;

    public ThreatIntelService(
            ThreatIntelRepository intelRepository,
            AlertRepository alertRepository,
            BlacklistRepository blacklistRepository) {
        this.intelRepository = intelRepository;
        this.alertRepository = alertRepository;
        this.blacklistRepository = blacklistRepository;
    }

    public List<ThreatIntelRecord> searchIntel(String query, String riskFilter) {
        String q = query == null ? "" : query.trim().toLowerCase();
        String rf = riskFilter == null ? "ALL" : riskFilter.trim().toUpperCase();
        return intelRepository.findAllIntel().stream()
            .filter(r -> q.isEmpty()
                || r.getIpAddress().toLowerCase().contains(q)
                || r.getThreatCategory().toLowerCase().contains(q)
                || r.getReputation().toLowerCase().contains(q)
                || r.getNotes().toLowerCase().contains(q))
            .filter(r -> "ALL".equals(rf) || r.getRiskLevel().name().equals(rf))
            .sorted(Comparator.comparingInt(ThreatIntelRecord::getRiskScore).reversed())
            .collect(Collectors.toList());
    }

    /** Returns count of generated alerts per IP using Java Streams. */
    public Map<String, Long> getAlertCountsByIp() {
        return alertRepository.findAllAlerts().stream()
            .collect(Collectors.groupingBy(Alert::getSourceIp, Collectors.counting()));
    }

    public Set<String> getBlacklistedIps() {
        return blacklistRepository.findAllBlacklistedIps();
    }

    public String addOrUpdateIntel(String ipRaw, String reputationRaw, String categoryRaw,
                                   String riskLevelRaw, String riskScoreRaw, String notesRaw) {
        String ip = ipRaw == null ? "" : ipRaw.trim();
        if (!ValidationUtil.isValidIp(ip)) {
            return "Invalid IPv4 address: " + ip;
        }
        String rep = (reputationRaw == null || reputationRaw.isBlank()) ? "SUSPICIOUS" : reputationRaw.trim().toUpperCase();
        String cat = (categoryRaw == null || categoryRaw.isBlank()) ? "Suspicious Activity" : categoryRaw.trim();
        ThreatSeverity level = ThreatSeverity.fromString(riskLevelRaw);
        int score = ValidationUtil.parseIntOrDefault(riskScoreRaw, 70);
        score = Math.max(0, Math.min(100, score));

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime firstSeen = intelRepository.findIntelByIp(ip)
            .map(ThreatIntelRecord::getFirstSeen)
            .orElse(now);

        ThreatIntelRecord record = new ThreatIntelRecord(
            ip, rep, cat, level, score, "SOC Analyst Entry",
            notesRaw == null ? "" : notesRaw.trim(), firstSeen, now
        );
        intelRepository.saveIntel(record);
        return null;
    }

    public boolean deleteIntel(String ip) {
        return intelRepository.removeIntel(ip);
    }
}
