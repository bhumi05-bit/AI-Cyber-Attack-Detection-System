package com.cyberguard.model;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Represents a single network activity log entry analyzed by CyberGuard.
 * Tracks both real ingested events and controlled simulated telemetry separately.
 */
public class LogRecord {
    private static final AtomicInteger COUNTER = new AtomicInteger(0);

    private int id;
    private LocalDateTime timestamp;
    private String sourceIp;
    private String destinationIp;
    private int destinationPort;
    private String protocol;
    private String activityType; // CONNECT, LOGIN_FAILED, LOGIN_SUCCESS, DATA_TRANSFER
    private long bytesTransferred;
    private String trafficStatus; // ALLOW, FLAGGED, BLOCKED
    private String dataOrigin;    // REAL or SIMULATED

    /** Creates a new REAL network log record with default gateway destination IP. */
    public LogRecord(String sourceIp, int destinationPort, String protocol, String activityType, long bytesTransferred) {
        this(COUNTER.incrementAndGet(), LocalDateTime.now(), sourceIp, "10.0.1.10",
             destinationPort, protocol, activityType, bytesTransferred, "ALLOW", "REAL");
    }

    /** Creates a new network log record with explicit destination IP, status, and origin. */
    public LogRecord(String sourceIp, String destinationIp, int destinationPort, String protocol,
                     String activityType, long bytesTransferred, String trafficStatus, String dataOrigin) {
        this(COUNTER.incrementAndGet(), LocalDateTime.now(), sourceIp, destinationIp,
             destinationPort, protocol, activityType, bytesTransferred, trafficStatus, dataOrigin);
    }

    /** Legacy 7-arg persistence constructor. */
    public LogRecord(int id, LocalDateTime timestamp, String sourceIp, int destinationPort,
                     String protocol, String activityType, long bytesTransferred) {
        this(id, timestamp, sourceIp, "10.0.1.10", destinationPort, protocol,
             activityType, bytesTransferred, "ALLOW", "REAL");
    }

    /** Full constructor for restoring persisted log records. */
    public LogRecord(int id, LocalDateTime timestamp, String sourceIp, String destinationIp,
                     int destinationPort, String protocol, String activityType,
                     long bytesTransferred, String trafficStatus, String dataOrigin) {
        this.id = id;
        this.timestamp = timestamp != null ? timestamp : LocalDateTime.now();
        this.sourceIp = sourceIp;
        this.destinationIp = (destinationIp == null || destinationIp.isBlank()) ? "10.0.1.10" : destinationIp;
        this.destinationPort = destinationPort;
        this.protocol = protocol;
        this.activityType = activityType;
        this.bytesTransferred = bytesTransferred;
        this.trafficStatus = (trafficStatus == null || trafficStatus.isBlank()) ? "ALLOW" : trafficStatus.toUpperCase();
        this.dataOrigin = "SIMULATED".equalsIgnoreCase(dataOrigin) ? "SIMULATED" : "REAL";
        syncCounter(id);
    }

    public static void syncCounter(int existingId) {
        COUNTER.accumulateAndGet(existingId, Math::max);
    }

    public static void resetCounter() {
        COUNTER.set(0);
    }

    public boolean isSimulated() {
        return "SIMULATED".equalsIgnoreCase(dataOrigin);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; syncCounter(id); }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getSourceIp() { return sourceIp; }
    public void setSourceIp(String sourceIp) { this.sourceIp = sourceIp; }

    public String getDestinationIp() { return destinationIp; }
    public void setDestinationIp(String destinationIp) { this.destinationIp = destinationIp; }

    public int getDestinationPort() { return destinationPort; }
    public void setDestinationPort(int destinationPort) { this.destinationPort = destinationPort; }

    public String getProtocol() { return protocol; }
    public void setProtocol(String protocol) { this.protocol = protocol; }

    public String getActivityType() { return activityType; }
    public void setActivityType(String activityType) { this.activityType = activityType; }

    public long getBytesTransferred() { return bytesTransferred; }
    public void setBytesTransferred(long bytesTransferred) { this.bytesTransferred = bytesTransferred; }

    public String getTrafficStatus() { return trafficStatus; }
    public void setTrafficStatus(String trafficStatus) { this.trafficStatus = trafficStatus; }

    public String getDataOrigin() { return dataOrigin; }
    public void setDataOrigin(String dataOrigin) { this.dataOrigin = dataOrigin; }
}
