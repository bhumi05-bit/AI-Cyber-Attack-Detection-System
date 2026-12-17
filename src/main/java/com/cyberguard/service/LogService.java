package com.cyberguard.service;

import com.cyberguard.model.LogRecord;
import com.cyberguard.repository.LogRepository;
import com.cyberguard.util.ValidationUtil;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Business logic for adding, validating, importing, streaming, filtering, and sorting network logs.
 */
public class LogService {
    private static final String[] SIM_HOSTS = {"10.0.1.10", "10.0.1.22", "10.0.2.15", "172.16.0.5"};
    private static final String[] SIM_SOURCES = {"192.168.10.24", "192.168.10.41", "203.0.113.72", "198.51.100.55", "185.220.101.7", "10.0.0.15"};
    private static final int[] SIM_PORTS = {80, 443, 22, 3389, 445, 53, 8080};
    private static final String[] SIM_PROTOS = {"HTTPS", "TCP", "HTTP", "UDP"};

    private final LogRepository logRepository;
    private final Random streamRng = new Random();

    public LogService(LogRepository logRepository) {
        this.logRepository = logRepository;
    }

    /** Convenience overload preserving original 5-parameter manual log API. */
    public String addLog(String ipRaw, String portRaw, String protocolRaw, String activityRaw, String bytesRaw) {
        return addLog(ipRaw, "10.0.1.10", portRaw, protocolRaw, activityRaw, bytesRaw, "REAL");
    }

    /** Full validated log ingestion supporting destination IP and data origin tracking. */
    public String addLog(String sourceIpRaw, String destIpRaw, String portRaw,
                         String protocolRaw, String activityRaw, String bytesRaw, String origin) {
        String ip = sourceIpRaw == null ? "" : sourceIpRaw.trim();
        String dstIp = (destIpRaw == null || destIpRaw.isBlank()) ? "10.0.1.10" : destIpRaw.trim();
        String proto = protocolRaw == null || protocolRaw.isBlank() ? "TCP" : protocolRaw.trim().toUpperCase();
        String activity = activityRaw == null ? "" : activityRaw.trim().toUpperCase();

        if (ValidationUtil.isBlank(ip)) return "Source IP address is required.";
        if (!ValidationUtil.isValidIp(ip)) return "Invalid source IPv4 address: " + ip;
        if (!ValidationUtil.isValidIp(dstIp)) return "Invalid destination IPv4 address: " + dstIp;
        if (ValidationUtil.isBlank(portRaw)) return "Destination port is required.";

        int port;
        try {
            port = Integer.parseInt(portRaw.trim());
        } catch (NumberFormatException e) {
            return "Destination port must be a valid integer between 1 and 65535.";
        }
        if (!ValidationUtil.isValidPort(port)) return "Destination port must be between 1 and 65535.";

        long bytes = 0;
        if (!ValidationUtil.isBlank(bytesRaw)) {
            try {
                bytes = Long.parseLong(bytesRaw.trim());
            } catch (NumberFormatException e) {
                return "Bytes transferred must be a whole non-negative number.";
            }
        }
        if (bytes < 0) return "Bytes transferred cannot be negative.";
        if (!ValidationUtil.isValidProtocol(proto)) return "Unsupported protocol '" + proto + "'.";
        if (!ValidationUtil.isValidActivity(activity)) return "Unknown activity type '" + activity + "'.";

        String status = deriveTrafficStatus(port, activity, bytes, false);
        String resolvedOrigin = "SIMULATED".equalsIgnoreCase(origin) ? "SIMULATED" : "REAL";
        logRepository.saveLog(new LogRecord(ip, dstIp, port, proto, activity, bytes, status, resolvedOrigin));
        return null;
    }

    public static String deriveTrafficStatus(int port, String activity, long bytes, boolean blacklisted) {
        if (blacklisted) return "BLOCKED";
        if ("LOGIN_FAILED".equals(activity)
                || DetectionEngine.SENSITIVE_PORTS.contains(port)
                || bytes >= DetectionEngine.LARGE_TRANSFER_BYTES) {
            return "FLAGGED";
        }
        return "ALLOW";
    }

    /** Parses CSV lines (`ip,port,protocol,action,bytes`) as REAL ingested records. */
    public CsvImportResult importCsv(String csvContent) {
        if (ValidationUtil.isBlank(csvContent)) {
            return new CsvImportResult(0, 0, List.of("CSV input is empty. Upload a .csv file or paste CSV rows."));
        }
        List<LogRecord> validBatch = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        int rejected = 0;
        String[] lines = csvContent.split("\\r?\\n");
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) continue;
            if (i == 0 && line.toLowerCase().startsWith("ip")) continue;
            String[] cols = line.split(",", -1);
            if (cols.length < 4) {
                rejected++;
                if (errors.size() < 5) {
                    errors.add("Line " + (i + 1) + ": expected at least 4 columns (ip,port,protocol,action[,bytes]).");
                }
                continue;
            }
            String err = validateCsvRow(cols);
            if (err != null) {
                rejected++;
                if (errors.size() < 5) errors.add("Line " + (i + 1) + ": " + err);
                continue;
            }
            String ip = cols[0].trim();
            int port = Integer.parseInt(cols[1].trim());
            String proto = cols[2].trim().isEmpty() ? "TCP" : cols[2].trim().toUpperCase();
            String activity = cols[3].trim().toUpperCase();
            long bytes = (cols.length > 4 && !cols[4].trim().isEmpty()) ? Long.parseLong(cols[4].trim()) : 0L;
            validBatch.add(new LogRecord(ip, "10.0.1.10", port, proto, activity, bytes,
                deriveTrafficStatus(port, activity, bytes, false), "REAL"));
        }
        if (!validBatch.isEmpty()) {
            logRepository.saveAllLogs(validBatch);
        }
        return new CsvImportResult(validBatch.size(), rejected, errors);
    }

    private String validateCsvRow(String[] cols) {
        if (!ValidationUtil.isValidIp(cols[0].trim())) return "Invalid IPv4 '" + cols[0].trim() + "'.";
        int port;
        try {
            port = Integer.parseInt(cols[1].trim());
        } catch (NumberFormatException e) {
            return "Invalid port '" + cols[1].trim() + "'.";
        }
        if (!ValidationUtil.isValidPort(port)) return "Port out of range (1-65535): " + port + ".";
        String proto = cols[2].trim().isEmpty() ? "TCP" : cols[2].trim().toUpperCase();
        if (!ValidationUtil.isValidProtocol(proto)) return "Unsupported protocol '" + proto + "'.";
        String activity = cols[3].trim().toUpperCase();
        if (!ValidationUtil.isValidActivity(activity)) return "Unknown activity '" + activity + "'.";
        if (cols.length > 4 && !cols[4].trim().isEmpty()) {
            try {
                long bytes = Long.parseLong(cols[4].trim());
                if (bytes < 0) return "Negative byte count (" + bytes + ").";
            } catch (NumberFormatException e) {
                return "Invalid bytes value '" + cols[4].trim() + "'.";
            }
        }
        return null;
    }

    /** Queries logs using Java Stream API filtering and sorting. */
    public List<LogRecord> searchAndFilter(String ipQuery, String protocol, String activity, String sortBy) {
        return searchAndFilter(ipQuery, protocol, activity, "ALL", sortBy);
    }

    public List<LogRecord> searchAndFilter(String ipQuery, String protocol, String activity, String originFilter, String sortBy) {
        String ipFilter = ipQuery == null ? "" : ipQuery.trim().toLowerCase();
        String protoFilter = protocol == null ? "" : protocol.trim().toUpperCase();
        String actFilter = activity == null ? "" : activity.trim().toUpperCase();
        String orig = originFilter == null ? "ALL" : originFilter.trim().toUpperCase();

        Comparator<LogRecord> comparator = switch (sortBy == null ? "newest" : sortBy) {
            case "oldest" -> Comparator.comparingInt(LogRecord::getId);
            case "ip" -> Comparator.comparing(LogRecord::getSourceIp).thenComparingInt(LogRecord::getId);
            case "port" -> Comparator.comparingInt(LogRecord::getDestinationPort).thenComparingInt(LogRecord::getId);
            case "bytes" -> Comparator.comparingLong(LogRecord::getBytesTransferred).reversed();
            default -> Comparator.comparingInt(LogRecord::getId).reversed();
        };

        return logRepository.findAllLogs().stream()
            .filter(r -> ipFilter.isEmpty()
                || r.getSourceIp().toLowerCase().contains(ipFilter)
                || r.getDestinationIp().toLowerCase().contains(ipFilter))
            .filter(r -> protoFilter.isEmpty() || "ALL".equals(protoFilter) || r.getProtocol().equalsIgnoreCase(protoFilter))
            .filter(r -> actFilter.isEmpty() || "ALL".equals(actFilter) || r.getActivityType().equalsIgnoreCase(actFilter))
            .filter(r -> "ALL".equals(orig) || r.getDataOrigin().equalsIgnoreCase(orig))
            .sorted(comparator)
            .collect(Collectors.toList());
    }

    public List<LogRecord> getAllLogs() {
        return logRepository.findAllLogs();
    }

    public long getUniqueIpCount() {
        return logRepository.findAllLogs().stream().map(LogRecord::getSourceIp).distinct().count();
    }

    public void clearAllLogs() {
        logRepository.clearAllLogs();
    }

    public void clearSimulatedLogs() {
        logRepository.clearSimulatedLogs();
    }

    /** Generates a controlled batch of simulated live network telemetry processed through LogRepository. */
    public List<LogRecord> generateLiveTelemetryBatch(int count, Set<String> blacklist) {
        int n = Math.max(1, Math.min(20, count));
        List<LogRecord> batch = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            String src = SIM_SOURCES[streamRng.nextInt(SIM_SOURCES.length)];
            String dst = SIM_HOSTS[streamRng.nextInt(SIM_HOSTS.length)];
            int port = SIM_PORTS[streamRng.nextInt(SIM_PORTS.length)];
            String proto = (port == 443) ? "HTTPS" : (port == 80 || port == 8080) ? "HTTP" : SIM_PROTOS[streamRng.nextInt(SIM_PROTOS.length)];
            String activity;
            long bytes;
            int roll = streamRng.nextInt(10);
            if (roll < 2 && port == 22) {
                activity = "LOGIN_FAILED";
                bytes = 0L;
            } else if (roll == 9) {
                activity = "DATA_TRANSFER";
                bytes = 62_000_000L + streamRng.nextInt(25_000_000);
            } else if (roll < 5) {
                activity = "LOGIN_SUCCESS";
                bytes = 800L + streamRng.nextInt(2400);
            } else {
                activity = "CONNECT";
                bytes = 350L + streamRng.nextInt(4500);
            }
            boolean blocked = blacklist != null && blacklist.contains(src);
            String status = deriveTrafficStatus(port, activity, bytes, blocked);
            batch.add(new LogRecord(src, dst, port, proto, activity, bytes, status, "SIMULATED"));
        }
        logRepository.saveAllLogs(batch);
        return batch;
    }

    /** Generates realistic sample SOC telemetry tagged as SIMULATED. */
    public int loadSampleData() {
        Random rng = new Random(7);
        List<LogRecord> sample = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            sample.add(new LogRecord("203.0.113.45", "10.0.1.22", 22, "TCP", "LOGIN_FAILED", 0, "FLAGGED", "SIMULATED"));
        }
        for (int p : new int[]{21, 22, 23, 25, 80, 110, 443, 3306}) {
            sample.add(new LogRecord("198.51.100.23", "10.0.1.10", p, "TCP", "CONNECT", 0,
                deriveTrafficStatus(p, "CONNECT", 0, false), "SIMULATED"));
        }
        for (int i = 0; i < 18; i++) {
            sample.add(new LogRecord("192.0.2.88", "10.0.1.10", 80, "HTTP", "CONNECT", 200L + rng.nextInt(300), "ALLOW", "SIMULATED"));
        }
        sample.add(new LogRecord("10.0.0.15", "198.51.100.90", 443, "HTTPS", "DATA_TRANSFER", 75_000_000L, "FLAGGED", "SIMULATED"));
        sample.add(new LogRecord("185.220.101.7", "10.0.1.10", 443, "TCP", "CONNECT", 1200L, "BLOCKED", "SIMULATED"));
        sample.add(new LogRecord("10.0.0.21", "10.0.1.15", 3389, "TCP", "CONNECT", 0L, "FLAGGED", "SIMULATED"));
        for (String ip : new String[]{"10.0.0.5", "10.0.0.6", "10.0.0.7"}) {
            sample.add(new LogRecord(ip, "10.0.1.10", 443, "HTTPS", "LOGIN_SUCCESS", 1500L, "ALLOW", "SIMULATED"));
            sample.add(new LogRecord(ip, "10.0.1.10", 80, "HTTP", "CONNECT", 800L, "ALLOW", "SIMULATED"));
        }
        logRepository.saveAllLogs(sample);
        return sample.size();
    }

    public String exportAsCsv(List<LogRecord> records) {
        StringBuilder sb = new StringBuilder("id,timestamp,source_ip,destination_ip,destination_port,protocol,activity_type,bytes_transferred,traffic_status,data_origin\n");
        for (LogRecord r : records) {
            sb.append(r.getId()).append(',')
              .append(r.getTimestamp()).append(',')
              .append(r.getSourceIp()).append(',')
              .append(r.getDestinationIp()).append(',')
              .append(r.getDestinationPort()).append(',')
              .append(r.getProtocol()).append(',')
              .append(r.getActivityType()).append(',')
              .append(r.getBytesTransferred()).append(',')
              .append(r.getTrafficStatus()).append(',')
              .append(r.getDataOrigin()).append('\n');
        }
        return sb.toString();
    }

    public record CsvImportResult(int accepted, int rejected, List<String> errors) {
    }
}
