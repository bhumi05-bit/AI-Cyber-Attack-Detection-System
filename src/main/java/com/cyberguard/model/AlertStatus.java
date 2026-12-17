package com.cyberguard.model;

/**
 * Lifecycle states of a security alert / incident.
 */
public enum AlertStatus {
    NEW,
    INVESTIGATING,
    CONTAINED,
    RESOLVED;

    public boolean isOpen() {
        return this != RESOLVED;
    }

    public static AlertStatus fromString(String value) {
        if (value == null) {
            return NEW;
        }
        try {
            return AlertStatus.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return NEW;
        }
    }
}
