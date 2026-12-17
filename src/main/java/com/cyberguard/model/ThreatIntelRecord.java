package com.cyberguard.model;

import java.time.LocalDateTime;

/**
 * Local Threat Intelligence entry describing known suspicious or monitored IP addresses.
 */
public class ThreatIntelRecord {
    private String ipAddress;
    private String reputation;     // MALICIOUS, SUSPICIOUS, MONITORED, CLEAN
    private String threatCategory; // Brute Force, Botnet C2, Scanner, Exfiltration, etc.
    private ThreatSeverity riskLevel;
    private int riskScore;
    private String sourceFeed;     // e.g. Local Demo Intel, SOC Analyst Entry
    private String notes;
    private LocalDateTime firstSeen;
    private LocalDateTime lastSeen;

    public ThreatIntelRecord(String ipAddress, String reputation, String threatCategory,
                             ThreatSeverity riskLevel, int riskScore, String sourceFeed,
                             String notes, LocalDateTime firstSeen, LocalDateTime lastSeen) {
        this.ipAddress = ipAddress;
        this.reputation = reputation;
        this.threatCategory = threatCategory;
        this.riskLevel = riskLevel != null ? riskLevel : ThreatSeverity.MEDIUM;
        this.riskScore = Math.max(0, Math.min(100, riskScore));
        this.sourceFeed = sourceFeed;
        this.notes = notes == null ? "" : notes;
        this.firstSeen = firstSeen != null ? firstSeen : LocalDateTime.now();
        this.lastSeen = lastSeen != null ? lastSeen : this.firstSeen;
    }

    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }

    public String getReputation() { return reputation; }
    public void setReputation(String reputation) { this.reputation = reputation; }

    public String getThreatCategory() { return threatCategory; }
    public void setThreatCategory(String threatCategory) { this.threatCategory = threatCategory; }

    public ThreatSeverity getRiskLevel() { return riskLevel; }
    public void setRiskLevel(ThreatSeverity riskLevel) { this.riskLevel = riskLevel; }

    public int getRiskScore() { return riskScore; }
    public void setRiskScore(int riskScore) { this.riskScore = Math.max(0, Math.min(100, riskScore)); }

    public String getSourceFeed() { return sourceFeed; }
    public void setSourceFeed(String sourceFeed) { this.sourceFeed = sourceFeed; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDateTime getFirstSeen() { return firstSeen; }
    public void setFirstSeen(LocalDateTime firstSeen) { this.firstSeen = firstSeen; }

    public LocalDateTime getLastSeen() { return lastSeen; }
    public void setLastSeen(LocalDateTime lastSeen) { this.lastSeen = lastSeen; }
}
