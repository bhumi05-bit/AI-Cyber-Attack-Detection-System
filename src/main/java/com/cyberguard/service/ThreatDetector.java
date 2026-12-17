package com.cyberguard.service;

import com.cyberguard.model.Alert;
import com.cyberguard.model.LogRecord;
import com.cyberguard.model.SocSettings;

import java.util.List;
import java.util.Set;

/**
 * Modular threat detector interface allowing deterministic rule engines
 * and future ML-based anomaly detectors to plug into AlertService cleanly.
 */
public interface ThreatDetector {
    String getEngineName();
    List<Alert> evaluate(List<LogRecord> logs, Set<String> blacklist, SocSettings settings);
}
