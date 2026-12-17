package com.cyberguard.model;

/**
 * Configurable detection thresholds and telemetry simulator preferences persisted across restarts.
 */
public class SocSettings {
    private int bruteForceLimit = 5;
    private int portScanLimit = 6;
    private int floodLimit = 15;
    private int largeTransferMb = 50;
    private boolean liveStreamEnabled = false;
    private int liveStreamBatchSize = 4;

    public SocSettings() {
    }

    public SocSettings(int bruteForceLimit, int portScanLimit, int floodLimit,
                       int largeTransferMb, boolean liveStreamEnabled, int liveStreamBatchSize) {
        this.bruteForceLimit = Math.max(2, bruteForceLimit);
        this.portScanLimit = Math.max(2, portScanLimit);
        this.floodLimit = Math.max(3, floodLimit);
        this.largeTransferMb = Math.max(1, largeTransferMb);
        this.liveStreamEnabled = liveStreamEnabled;
        this.liveStreamBatchSize = Math.max(1, Math.min(20, liveStreamBatchSize));
    }

    public int getBruteForceLimit() { return bruteForceLimit; }
    public void setBruteForceLimit(int bruteForceLimit) { this.bruteForceLimit = Math.max(2, bruteForceLimit); }

    public int getPortScanLimit() { return portScanLimit; }
    public void setPortScanLimit(int portScanLimit) { this.portScanLimit = Math.max(2, portScanLimit); }

    public int getFloodLimit() { return floodLimit; }
    public void setFloodLimit(int floodLimit) { this.floodLimit = Math.max(3, floodLimit); }

    public int getLargeTransferMb() { return largeTransferMb; }
    public void setLargeTransferMb(int largeTransferMb) { this.largeTransferMb = Math.max(1, largeTransferMb); }

    public boolean isLiveStreamEnabled() { return liveStreamEnabled; }
    public void setLiveStreamEnabled(boolean liveStreamEnabled) { this.liveStreamEnabled = liveStreamEnabled; }

    public int getLiveStreamBatchSize() { return liveStreamBatchSize; }
    public void setLiveStreamBatchSize(int liveStreamBatchSize) { this.liveStreamBatchSize = Math.max(1, Math.min(20, liveStreamBatchSize)); }
}
