package com.cyberguard.repository;

import com.cyberguard.model.LogRecord;
import java.util.List;

/**
 * Persistence contract for network activity log records.
 */
public interface LogRepository {
    List<LogRecord> findAllLogs();
    void saveLog(LogRecord record);
    void saveAllLogs(List<LogRecord> records);
    void clearAllLogs();
    void clearSimulatedLogs();
    boolean isStorageHealthy();
}
