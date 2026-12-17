package com.cyberguard.service;

import com.cyberguard.model.Alert;
import com.cyberguard.model.LogRecord;
import com.cyberguard.model.SimulationResult;
import com.cyberguard.repository.BlacklistRepository;
import com.cyberguard.repository.LogRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Attack Simulation Lab service.
 * Generates scenario telemetry tagged SIMULATED, persists it to LogRepository,
 * and passes it through the real Java DetectionEngine & AlertService.
 */
public class SimulationService {
    private final LogRepository logRepository;
    private final AlertService alertService;
    private final BlacklistRepository blacklistRepository;

    private volatile SimulationResult lastResult;

    public SimulationService(LogRepository logRepository, AlertService alertService, BlacklistRepository blacklistRepository) {
        this.logRepository = logRepository;
        this.alertService = alertService;
        this.blacklistRepository = blacklistRepository;
    }

    public SimulationResult getLastResult() {
        return lastResult;
    }

    public synchronized SimulationResult runScenario(String scenarioId) {
        String id = scenarioId == null ? "suspicious-login" : scenarioId.trim().toLowerCase();
        List<LogRecord> generated = new ArrayList<>();
        String title;
        String desc;
        Random rng = new Random();

        switch (id) {
            case "traffic-spike" -> {
                title = "Unusual Traffic Spike (Data Exfiltration)";
                desc = "Simulates an internal host uploading an abnormally large encrypted payload to an external endpoint.";
                generated.add(new LogRecord("10.0.4.77", "198.51.100.90", 443, "HTTPS", "DATA_TRANSFER", 84_000_000L, "FLAGGED", "SIMULATED"));
                generated.add(new LogRecord("10.0.4.77", "198.51.100.90", 443, "HTTPS", "DATA_TRANSFER", 72_000_000L, "FLAGGED", "SIMULATED"));
            }
            case "connection-burst" -> {
                title = "Repeated Connection Attempts & Port Scan";
                desc = "Simulates rapid connection flooding combined with multi-port service discovery.";
                int[] ports = {21, 22, 23, 25, 80, 110, 443, 3306};
                for (int p : ports) {
                    generated.add(new LogRecord("192.0.2.144", "10.0.1.10", p, "TCP", "CONNECT", 250L,
                        LogService.deriveTrafficStatus(p, "CONNECT", 250L, false), "SIMULATED"));
                }
                for (int i = 0; i < 12; i++) {
                    generated.add(new LogRecord("192.0.2.144", "10.0.1.10", 80, "HTTP", "CONNECT", 300L + rng.nextInt(400), "ALLOW", "SIMULATED"));
                }
            }
            case "suspicious-ip" -> {
                title = "Suspicious Blacklisted IP & Sensitive Port Activity";
                desc = "Simulates traffic from a known blacklisted IP targeting sensitive RDP (3389) and SMB (445) ports.";
                String blIp = blacklistRepository.findAllBlacklistedIps().stream().findFirst().orElse("185.220.101.7");
                generated.add(new LogRecord(blIp, "10.0.1.15", 3389, "TCP", "CONNECT", 1400L, "BLOCKED", "SIMULATED"));
                generated.add(new LogRecord(blIp, "10.0.1.18", 445, "TCP", "CONNECT", 2200L, "BLOCKED", "SIMULATED"));
                generated.add(new LogRecord("10.0.0.31", "10.0.1.15", 3389, "TCP", "CONNECT", 0L, "FLAGGED", "SIMULATED"));
            }
            default -> {
                id = "suspicious-login";
                title = "Suspicious Login Activity (Brute Force)";
                desc = "Simulates repeated failed SSH authentication attempts from an external source IP.";
                for (int i = 0; i < 7; i++) {
                    generated.add(new LogRecord("203.0.113.105", "10.0.1.22", 22, "TCP", "LOGIN_FAILED", 0L, "FLAGGED", "SIMULATED"));
                }
            }
        }

        // Persist simulated logs and execute the REAL Java DetectionEngine via AlertService
        logRepository.saveAllLogs(generated);
        int newAlertsCreated = alertService.runDetection();
        List<Alert> engineFindings = alertService.previewDetection(generated);

        SimulationResult result = new SimulationResult(
            id,
            title,
            desc,
            generated.size(),
            newAlertsCreated,
            generated,
            engineFindings,
            LocalDateTime.now()
        );
        this.lastResult = result;
        return result;
    }
}
