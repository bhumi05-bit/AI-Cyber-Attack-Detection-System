package com.cyberguard.service;

import com.cyberguard.model.Alert;
import com.cyberguard.model.LogRecord;
import com.cyberguard.model.SocSettings;
import com.cyberguard.model.ThreatSeverity;
import com.cyberguard.util.ValidationUtil;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Explainable rule-based threat detection engine.
 * Evaluates grouped network logs against configurable thresholds and assigns
 * a transparent 0-100 risk score and recommended defensive action to each finding.
 */
public class DetectionEngine implements ThreatDetector {
    public static final int BRUTE_FORCE_LIMIT = 5;
    public static final int BRUTE_FORCE_CRITICAL_LIMIT = 10;
    public static final int PORT_SCAN_LIMIT = 6;
    public static final int FLOOD_LIMIT = 15;
    public static final long LARGE_TRANSFER_BYTES = 50_000_000L;
    public static final long CUMULATIVE_TRANSFER_BYTES = 150_000_000L;
    public static final Set<Integer> SENSITIVE_PORTS = new TreeSet<>(Set.of(23, 135, 445, 3389));

    @Override
    public String getEngineName() {
        return "CyberGuard Explainable Rule Engine v2.0";
    }

    @Override
    public List<Alert> evaluate(List<LogRecord> logs, Set<String> blacklist, SocSettings settings) {
        return analyze(logs, blacklist, settings != null ? settings : new SocSettings());
    }

    public static List<Alert> analyze(List<LogRecord> logs, Set<String> blacklist) {
        return analyze(logs, blacklist, new SocSettings());
    }

    public static List<Alert> analyze(List<LogRecord> logs, Set<String> blacklist, SocSettings cfg) {
        List<Alert> detected = new ArrayList<>();
        if (logs == null || logs.isEmpty()) {
            return detected;
        }

        int bfLimit = cfg.getBruteForceLimit();
        int psLimit = cfg.getPortScanLimit();
        int flLimit = cfg.getFloodLimit();
        long transferLimit = cfg.getLargeTransferMb() * 1_000_000L;
        long cumulativeLimit = Math.max(CUMULATIVE_TRANSFER_BYTES, transferLimit * 3L);

        Map<String, List<LogRecord>> logsByIp = logs.stream()
            .collect(Collectors.groupingBy(
                LogRecord::getSourceIp,
                LinkedHashMap::new,
                Collectors.toList()
            ));

        for (Map.Entry<String, List<LogRecord>> entry : logsByIp.entrySet()) {
            String ip = entry.getKey();
            List<LogRecord> records = entry.getValue();

            int failedLogins = 0;
            int sensitiveHits = 0;
            Set<Integer> distinctPorts = new HashSet<>();
            Set<Integer> hitSensitivePorts = new TreeSet<>();
            long maxSingleTransfer = 0L;
            long totalBytes = 0L;

            for (LogRecord record : records) {
                if ("LOGIN_FAILED".equals(record.getActivityType())) {
                    failedLogins++;
                }
                if (SENSITIVE_PORTS.contains(record.getDestinationPort())) {
                    sensitiveHits++;
                    hitSensitivePorts.add(record.getDestinationPort());
                }
                distinctPorts.add(record.getDestinationPort());
                maxSingleTransfer = Math.max(maxSingleTransfer, record.getBytesTransferred());
                totalBytes += record.getBytesTransferred();
            }

            if (blacklist != null && blacklist.contains(ip)) {
                int risk = Math.min(100, 90 + Math.min(10, records.size()));
                detected.add(new Alert(
                    "Blacklisted IP",
                    ThreatSeverity.CRITICAL,
                    risk,
                    ip,
                    "Traffic observed from known blacklisted address across " + records.size() + " event(s).",
                    "Drop all packets from " + ip + " at perimeter firewall and inspect affected target ports."
                ));
            }

            if (failedLogins >= bfLimit) {
                boolean isCrit = failedLogins >= Math.max(BRUTE_FORCE_CRITICAL_LIMIT, bfLimit * 2);
                int risk = Math.min(98, 65 + (failedLogins - bfLimit) * 5);
                detected.add(new Alert(
                    "Brute Force Login",
                    isCrit ? ThreatSeverity.CRITICAL : ThreatSeverity.HIGH,
                    risk,
                    ip,
                    failedLogins + " failed login attempts detected (threshold: " + bfLimit + ").",
                    "Temporarily block " + ip + ", enforce account lockout/MFA, and audit SSH/auth logs."
                ));
            }

            if (distinctPorts.size() >= psLimit) {
                TreeSet<Integer> sortedPorts = new TreeSet<>(distinctPorts);
                int risk = Math.min(92, 68 + (distinctPorts.size() - psLimit) * 4);
                detected.add(new Alert(
                    "Port Scan",
                    ThreatSeverity.HIGH,
                    risk,
                    ip,
                    "Probed " + distinctPorts.size() + " distinct destination ports: " + sortedPorts,
                    "Enable port-scan rate limiting on perimeter IDS and isolate scanned internal hosts."
                ));
            }

            if (records.size() >= flLimit) {
                int risk = Math.min(95, 70 + (records.size() - flLimit) * 2);
                detected.add(new Alert(
                    "Request Flood (DoS)",
                    ThreatSeverity.HIGH,
                    risk,
                    ip,
                    records.size() + " rapid requests received from one IP (threshold: " + flLimit + ").",
                    "Apply upstream rate-limiting / WAF throttling for " + ip + " and inspect service latency."
                ));
            }

            if (maxSingleTransfer >= transferLimit || totalBytes >= cumulativeLimit) {
                boolean high = maxSingleTransfer >= 250_000_000L;
                int risk = high ? 84 : 62;
                detected.add(new Alert(
                    "Large Data Transfer",
                    high ? ThreatSeverity.HIGH : ThreatSeverity.MEDIUM,
                    risk,
                    ip,
                    "Unusual traffic volume: peak single flow " + ValidationUtil.formatBytes(maxSingleTransfer)
                        + ", cumulative " + ValidationUtil.formatBytes(totalBytes) + ".",
                    "Verify destination legitimacy, inspect DLP alerts, and revoke compromised session tokens."
                ));
            }

            if (sensitiveHits > 0) {
                int risk = Math.min(78, 52 + sensitiveHits * 6);
                detected.add(new Alert(
                    "Sensitive Port Access",
                    ThreatSeverity.MEDIUM,
                    risk,
                    ip,
                    sensitiveHits + " connection attempt(s) targeting administrative ports: " + hitSensitivePorts,
                    "Restrict ports " + hitSensitivePorts + " to VPN/bastion hosts via firewall ACLs."
                ));
            }
        }

        return detected;
    }
}
