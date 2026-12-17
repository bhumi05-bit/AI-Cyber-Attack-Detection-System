package com.cyberguard.model;

/**
 * Standardized severity levels for detected security threats.
 */
public enum ThreatSeverity {
    CRITICAL(4),
    HIGH(3),
    MEDIUM(2),
    LOW(1);

    private final int weight;

    ThreatSeverity(int weight) {
        this.weight = weight;
    }

    public int getWeight() {
        return weight;
    }

    public static ThreatSeverity fromString(String value) {
        if (value == null) {
            return LOW;
        }
        try {
            return ThreatSeverity.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return LOW;
        }
    }
}
