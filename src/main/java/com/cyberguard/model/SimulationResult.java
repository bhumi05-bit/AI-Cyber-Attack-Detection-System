package com.cyberguard.model;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Captures the real backend execution output of an Attack Simulation Lab scenario.
 */
public record SimulationResult(
    String scenarioId,
    String scenarioTitle,
    String scenarioDescription,
    int eventsGenerated,
    int newAlertsCreated,
    List<LogRecord> generatedLogs,
    List<Alert> engineFindings,
    LocalDateTime executedAt
) {
}
