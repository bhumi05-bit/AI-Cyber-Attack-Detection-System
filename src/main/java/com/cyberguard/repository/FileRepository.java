package com.cyberguard.repository;

import com.cyberguard.model.Admin;
import com.cyberguard.model.Alert;
import com.cyberguard.model.AlertStatus;
import com.cyberguard.model.LogRecord;
import com.cyberguard.model.SocSettings;
import com.cyberguard.model.ThreatIntelRecord;
import com.cyberguard.model.ThreatSeverity;
import com.cyberguard.util.FileUtil;
import com.cyberguard.util.SecurityUtil;
import com.cyberguard.util.ValidationUtil;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Thread-safe file-backed persistence implementation using Java Collections
 * synchronized via ReentrantReadWriteLock with atomic file writes.
 */
public class FileRepository implements
        LogRepository, AlertRepository, BlacklistRepository, AdminRepository,
        ThreatIntelRepository, SettingsRepository {

    private final Path dataDir;
    private final Path logsFile;
    private final Path alertsFile;
    private final Path blacklistFile;
    private final Path adminsFile;
    private final Path intelFile;
    private final Path settingsFile;

    private final List<LogRecord> logs = new ArrayList<>();
    private final List<Alert> alerts = new ArrayList<>();
    private final Set<String> blacklist = new TreeSet<>();
    private final Map<String, Admin> admins = new HashMap<>();
    private final Map<String, ThreatIntelRecord> intelMap = new LinkedHashMap<>();
    private SocSettings settings = new SocSettings();

    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    private volatile String lastIoWarning = null;

    public FileRepository() {
        this(Paths.get("data"));
    }

    public FileRepository(Path dataDir) {
        this.dataDir = dataDir;
        this.logsFile = dataDir.resolve("network_logs.dat");
        this.alertsFile = dataDir.resolve("security_alerts.dat");
        this.blacklistFile = dataDir.resolve("blacklist.dat");
        this.adminsFile = dataDir.resolve("admins.dat");
        this.intelFile = dataDir.resolve("threat_intel.dat");
        this.settingsFile = dataDir.resolve("settings.dat");
        loadAllFromDisk();
    }

    public Path getDataDirectory() {
        return dataDir.toAbsolutePath();
    }

    public String getLastIoWarning() {
        return lastIoWarning;
    }

    private void loadAllFromDisk() {
        lock.writeLock().lock();
        try {
            FileUtil.ensureDirectory(dataDir);
            loadAdmins();
            loadBlacklist();
            loadLogs();
            loadAlerts();
            loadIntel();
            loadSettingsLocked();
        } catch (IOException e) {
            lastIoWarning = "Warning initializing data directory: " + e.getMessage();
            ensureDefaultAdminLocked();
            ensureDefaultBlacklistLocked();
            ensureDefaultIntelLocked();
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void loadAdmins() throws IOException {
        admins.clear();
        for (String line : FileUtil.readLines(adminsFile)) {
            String[] p = line.split("\\|", -1);
            if (p.length >= 5) {
                int id = ValidationUtil.parseIntOrDefault(p[0], 1);
                Admin admin = new Admin(
                    id,
                    ValidationUtil.decodeField(p[1]),
                    ValidationUtil.decodeField(p[2]),
                    ValidationUtil.decodeField(p[3]),
                    ValidationUtil.decodeField(p[4])
                );
                admins.put(admin.getUsername(), admin);
            }
        }
        ensureDefaultAdminLocked();
    }

    private void ensureDefaultAdminLocked() {
        boolean changed = admins.remove("admin") != null;
        if (!admins.containsKey("Bhumi")) {
            admins.put("Bhumi", new Admin(1, "Bhumi", SecurityUtil.sha256("hii123"), "Bhumi", "SOC_ADMIN"));
            changed = true;
        }
        if (!admins.containsKey("Ishika")) {
            admins.put("Ishika", new Admin(2, "Ishika", SecurityUtil.sha256("hey123"), "Ishika", "SOC_ADMIN"));
            changed = true;
        }
        if (changed) {
            persistAdminsLocked();
        }
    }

    private void loadBlacklist() throws IOException {
        blacklist.clear();
        List<String> lines = FileUtil.readLines(blacklistFile);
        if (lines.isEmpty() && !Files.exists(blacklistFile)) {
            ensureDefaultBlacklistLocked();
            return;
        }
        for (String line : lines) {
            String ip = line.trim();
            if (ValidationUtil.isValidIp(ip)) {
                blacklist.add(ip);
            }
        }
    }

    private void ensureDefaultBlacklistLocked() {
        blacklist.add("185.220.101.7");
        blacklist.add("45.155.205.9");
        persistBlacklistLocked();
    }

    private void loadLogs() throws IOException {
        logs.clear();
        LogRecord.resetCounter();
        for (String line : FileUtil.readLines(logsFile)) {
            String[] p = line.split("\\|", -1);
            try {
                if (p.length >= 10) {
                    logs.add(new LogRecord(
                        Integer.parseInt(p[0]),
                        LocalDateTime.parse(p[1]),
                        ValidationUtil.decodeField(p[2]),
                        ValidationUtil.decodeField(p[3]),
                        Integer.parseInt(p[4]),
                        ValidationUtil.decodeField(p[5]),
                        ValidationUtil.decodeField(p[6]),
                        Long.parseLong(p[7]),
                        ValidationUtil.decodeField(p[8]),
                        ValidationUtil.decodeField(p[9])
                    ));
                } else if (p.length >= 7) {
                    logs.add(new LogRecord(
                        Integer.parseInt(p[0]),
                        LocalDateTime.parse(p[1]),
                        ValidationUtil.decodeField(p[2]),
                        Integer.parseInt(p[3]),
                        ValidationUtil.decodeField(p[4]),
                        ValidationUtil.decodeField(p[5]),
                        Long.parseLong(p[6])
                    ));
                }
            } catch (RuntimeException ignored) {
                // Skip malformed line safely
            }
        }
    }

    private void loadAlerts() throws IOException {
        alerts.clear();
        Alert.resetCounter();
        for (String line : FileUtil.readLines(alertsFile)) {
            String[] p = line.split("\\|", -1);
            try {
                if (p.length >= 14) {
                    String histRaw = ValidationUtil.decodeField(p[13]);
                    List<String> hist = histRaw.isEmpty() ? null : Arrays.asList(histRaw.split("\n"));
                    alerts.add(new Alert(
                        Integer.parseInt(p[0]),
                        ValidationUtil.decodeField(p[1]),
                        ValidationUtil.decodeField(p[2]),
                        ThreatSeverity.fromString(p[3]),
                        Integer.parseInt(p[4]),
                        LocalDateTime.parse(p[5]),
                        ValidationUtil.decodeField(p[6]),
                        ValidationUtil.decodeField(p[7]),
                        AlertStatus.fromString(p[8]),
                        ValidationUtil.decodeField(p[9]),
                        ValidationUtil.decodeField(p[10]),
                        p[11].isEmpty() ? null : LocalDateTime.parse(p[11]),
                        p[12].isEmpty() ? null : ValidationUtil.decodeField(p[12]),
                        hist
                    ));
                } else if (p.length >= 9) {
                    alerts.add(new Alert(
                        Integer.parseInt(p[0]),
                        ValidationUtil.decodeField(p[1]),
                        ValidationUtil.decodeField(p[2]),
                        ThreatSeverity.fromString(p[3]),
                        LocalDateTime.parse(p[4]),
                        ValidationUtil.decodeField(p[5]),
                        AlertStatus.fromString(p[6]),
                        p[7].isEmpty() ? null : LocalDateTime.parse(p[7]),
                        p[8].isEmpty() ? null : ValidationUtil.decodeField(p[8])
                    ));
                }
            } catch (RuntimeException ignored) {
                // Skip malformed alert row
            }
        }
    }

    private void loadIntel() throws IOException {
        intelMap.clear();
        List<String> lines = FileUtil.readLines(intelFile);
        if (lines.isEmpty() && !Files.exists(intelFile)) {
            ensureDefaultIntelLocked();
            return;
        }
        for (String line : lines) {
            String[] p = line.split("\\|", -1);
            if (p.length >= 9) {
                try {
                    ThreatIntelRecord r = new ThreatIntelRecord(
                        ValidationUtil.decodeField(p[0]),
                        ValidationUtil.decodeField(p[1]),
                        ValidationUtil.decodeField(p[2]),
                        ThreatSeverity.fromString(p[3]),
                        Integer.parseInt(p[4]),
                        ValidationUtil.decodeField(p[5]),
                        ValidationUtil.decodeField(p[6]),
                        LocalDateTime.parse(p[7]),
                        LocalDateTime.parse(p[8])
                    );
                    intelMap.put(r.getIpAddress(), r);
                } catch (RuntimeException ignored) {
                }
            }
        }
    }

    private void ensureDefaultIntelLocked() {
        LocalDateTime now = LocalDateTime.now();
        List<ThreatIntelRecord> seed = List.of(
            new ThreatIntelRecord("185.220.101.7", "MALICIOUS", "Anonymizer / Exit Node", ThreatSeverity.CRITICAL, 94,
                "Local Demo Intel", "Known high-risk external relay frequently observed in credential stuffing.", now.minusDays(14), now.minusHours(2)),
            new ThreatIntelRecord("45.155.205.9", "MALICIOUS", "Automated Scanner", ThreatSeverity.CRITICAL, 90,
                "Local Demo Intel", "Persistent SSH/Telnet brute-force and port enumeration source.", now.minusDays(10), now.minusHours(5)),
            new ThreatIntelRecord("203.0.113.45", "SUSPICIOUS", "Brute Force Login", ThreatSeverity.HIGH, 82,
                "Local Demo Intel", "TEST-NET-3 demonstration host exhibiting repeated authentication failures.", now.minusDays(3), now.minusMinutes(20)),
            new ThreatIntelRecord("198.51.100.23", "SUSPICIOUS", "Port Scan", ThreatSeverity.HIGH, 78,
                "Local Demo Intel", "TEST-NET-2 host observed probing multiple administrative ports.", now.minusDays(2), now.minusMinutes(40)),
            new ThreatIntelRecord("192.0.2.88", "MONITORED", "Request Flood (DoS)", ThreatSeverity.MEDIUM, 65,
                "Local Demo Intel", "TEST-NET-1 burst traffic demonstration address.", now.minusDays(1), now.minusMinutes(10))
        );
        for (ThreatIntelRecord r : seed) {
            intelMap.put(r.getIpAddress(), r);
        }
        persistIntelLocked();
    }

    private void loadSettingsLocked() throws IOException {
        List<String> lines = FileUtil.readLines(settingsFile);
        if (lines.isEmpty()) {
            this.settings = new SocSettings();
            persistSettingsLocked();
            return;
        }
        String[] p = lines.get(0).split("\\|", -1);
        if (p.length >= 6) {
            this.settings = new SocSettings(
                ValidationUtil.parseIntOrDefault(p[0], 5),
                ValidationUtil.parseIntOrDefault(p[1], 6),
                ValidationUtil.parseIntOrDefault(p[2], 15),
                ValidationUtil.parseIntOrDefault(p[3], 50),
                Boolean.parseBoolean(p[4]),
                ValidationUtil.parseIntOrDefault(p[5], 4)
            );
        }
    }

    private void persistAdminsLocked() {
        List<String> lines = new ArrayList<>();
        for (Admin a : admins.values()) {
            lines.add(a.getId() + "|"
                + ValidationUtil.encodeField(a.getUsername()) + "|"
                + ValidationUtil.encodeField(a.getPasswordHash()) + "|"
                + ValidationUtil.encodeField(a.getFullName()) + "|"
                + ValidationUtil.encodeField(a.getRole()));
        }
        writeSafe(adminsFile, lines, "admins");
    }

    private void persistBlacklistLocked() {
        writeSafe(blacklistFile, new ArrayList<>(blacklist), "blacklist");
    }

    private void persistLogsLocked() {
        List<String> lines = new ArrayList<>(logs.size());
        for (LogRecord r : logs) {
            lines.add(r.getId() + "|"
                + r.getTimestamp() + "|"
                + ValidationUtil.encodeField(r.getSourceIp()) + "|"
                + ValidationUtil.encodeField(r.getDestinationIp()) + "|"
                + r.getDestinationPort() + "|"
                + ValidationUtil.encodeField(r.getProtocol()) + "|"
                + ValidationUtil.encodeField(r.getActivityType()) + "|"
                + r.getBytesTransferred() + "|"
                + ValidationUtil.encodeField(r.getTrafficStatus()) + "|"
                + ValidationUtil.encodeField(r.getDataOrigin()));
        }
        writeSafe(logsFile, lines, "network logs");
    }

    private void persistAlertsLocked() {
        List<String> lines = new ArrayList<>(alerts.size());
        for (Alert a : alerts) {
            String histJoined = String.join("\n", a.getActivityHistory());
            lines.add(a.getId() + "|"
                + ValidationUtil.encodeField(a.getSourceIp()) + "|"
                + ValidationUtil.encodeField(a.getThreatCategory()) + "|"
                + a.getSeverity().name() + "|"
                + a.getRiskScore() + "|"
                + a.getDetectionTimestamp() + "|"
                + ValidationUtil.encodeField(a.getDescription()) + "|"
                + ValidationUtil.encodeField(a.getRecommendedAction()) + "|"
                + a.getStatus().name() + "|"
                + ValidationUtil.encodeField(a.getAssignedTo()) + "|"
                + ValidationUtil.encodeField(a.getInvestigationNotes()) + "|"
                + (a.getResolvedTimestamp() == null ? "" : a.getResolvedTimestamp().toString()) + "|"
                + (a.getResolvedBy() == null ? "" : ValidationUtil.encodeField(a.getResolvedBy())) + "|"
                + ValidationUtil.encodeField(histJoined));
        }
        writeSafe(alertsFile, lines, "security alerts");
    }

    private void persistIntelLocked() {
        List<String> lines = new ArrayList<>(intelMap.size());
        for (ThreatIntelRecord r : intelMap.values()) {
            lines.add(ValidationUtil.encodeField(r.getIpAddress()) + "|"
                + ValidationUtil.encodeField(r.getReputation()) + "|"
                + ValidationUtil.encodeField(r.getThreatCategory()) + "|"
                + r.getRiskLevel().name() + "|"
                + r.getRiskScore() + "|"
                + ValidationUtil.encodeField(r.getSourceFeed()) + "|"
                + ValidationUtil.encodeField(r.getNotes()) + "|"
                + r.getFirstSeen() + "|"
                + r.getLastSeen());
        }
        writeSafe(intelFile, lines, "threat intel");
    }

    private void persistSettingsLocked() {
        String line = settings.getBruteForceLimit() + "|"
            + settings.getPortScanLimit() + "|"
            + settings.getFloodLimit() + "|"
            + settings.getLargeTransferMb() + "|"
            + settings.isLiveStreamEnabled() + "|"
            + settings.getLiveStreamBatchSize();
        writeSafe(settingsFile, List.of(line), "settings");
    }

    private void writeSafe(Path file, List<String> lines, String label) {
        try {
            FileUtil.writeLinesAtomic(file, lines);
            lastIoWarning = null;
        } catch (IOException e) {
            lastIoWarning = "Failed to persist " + label + ": " + e.getMessage();
        }
    }

    // ---- AdminRepository ----

    @Override
    public Optional<Admin> findAdminByUsername(String username) {
        if (username == null) return Optional.empty();
        lock.readLock().lock();
        try {
            return Optional.ofNullable(admins.get(username.trim()));
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public void ensureDefaultAdmin() {
        lock.writeLock().lock();
        try {
            ensureDefaultAdminLocked();
        } finally {
            lock.writeLock().unlock();
        }
    }

    // ---- LogRepository ----

    @Override
    public List<LogRecord> findAllLogs() {
        lock.readLock().lock();
        try {
            return Collections.unmodifiableList(new ArrayList<>(logs));
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public void saveLog(LogRecord record) {
        lock.writeLock().lock();
        try {
            logs.add(record);
            persistLogsLocked();
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public void saveAllLogs(List<LogRecord> records) {
        if (records == null || records.isEmpty()) return;
        lock.writeLock().lock();
        try {
            logs.addAll(records);
            persistLogsLocked();
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public void clearAllLogs() {
        lock.writeLock().lock();
        try {
            logs.clear();
            persistLogsLocked();
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public void clearSimulatedLogs() {
        lock.writeLock().lock();
        try {
            logs.removeIf(LogRecord::isSimulated);
            persistLogsLocked();
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public boolean isStorageHealthy() {
        return Files.isDirectory(dataDir) && Files.isWritable(dataDir) && lastIoWarning == null;
    }

    // ---- AlertRepository ----

    @Override
    public List<Alert> findAllAlerts() {
        lock.readLock().lock();
        try {
            return Collections.unmodifiableList(new ArrayList<>(alerts));
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public Optional<Alert> findAlertById(int id) {
        lock.readLock().lock();
        try {
            return alerts.stream().filter(a -> a.getId() == id).findFirst();
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public void saveAllAlerts(List<Alert> newAlerts) {
        if (newAlerts == null || newAlerts.isEmpty()) return;
        lock.writeLock().lock();
        try {
            alerts.addAll(newAlerts);
            persistAlertsLocked();
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public void updateAlert(Alert alert) {
        lock.writeLock().lock();
        try {
            for (int i = 0; i < alerts.size(); i++) {
                if (alerts.get(i).getId() == alert.getId()) {
                    alerts.set(i, alert);
                    break;
                }
            }
            persistAlertsLocked();
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public void clearAllAlerts() {
        lock.writeLock().lock();
        try {
            alerts.clear();
            persistAlertsLocked();
        } finally {
            lock.writeLock().unlock();
        }
    }

    // ---- BlacklistRepository ----

    @Override
    public Set<String> findAllBlacklistedIps() {
        lock.readLock().lock();
        try {
            return Collections.unmodifiableSet(new TreeSet<>(blacklist));
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public boolean addBlacklistedIp(String ip) {
        lock.writeLock().lock();
        try {
            boolean added = blacklist.add(ip.trim());
            if (added) persistBlacklistLocked();
            return added;
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public boolean removeBlacklistedIp(String ip) {
        lock.writeLock().lock();
        try {
            boolean removed = blacklist.remove(ip.trim());
            if (removed) persistBlacklistLocked();
            return removed;
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public boolean isBlacklisted(String ip) {
        lock.readLock().lock();
        try {
            return ip != null && blacklist.contains(ip.trim());
        } finally {
            lock.readLock().unlock();
        }
    }

    // ---- ThreatIntelRepository ----

    @Override
    public List<ThreatIntelRecord> findAllIntel() {
        lock.readLock().lock();
        try {
            return Collections.unmodifiableList(new ArrayList<>(intelMap.values()));
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public Optional<ThreatIntelRecord> findIntelByIp(String ip) {
        if (ip == null) return Optional.empty();
        lock.readLock().lock();
        try {
            return Optional.ofNullable(intelMap.get(ip.trim()));
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public void saveIntel(ThreatIntelRecord record) {
        lock.writeLock().lock();
        try {
            intelMap.put(record.getIpAddress().trim(), record);
            persistIntelLocked();
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public boolean removeIntel(String ip) {
        if (ip == null) return false;
        lock.writeLock().lock();
        try {
            boolean removed = intelMap.remove(ip.trim()) != null;
            if (removed) persistIntelLocked();
            return removed;
        } finally {
            lock.writeLock().unlock();
        }
    }

    // ---- SettingsRepository ----

    @Override
    public SocSettings loadSettings() {
        lock.readLock().lock();
        try {
            return new SocSettings(
                settings.getBruteForceLimit(),
                settings.getPortScanLimit(),
                settings.getFloodLimit(),
                settings.getLargeTransferMb(),
                settings.isLiveStreamEnabled(),
                settings.getLiveStreamBatchSize()
            );
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public void saveSettings(SocSettings newSettings) {
        if (newSettings == null) return;
        lock.writeLock().lock();
        try {
            this.settings = new SocSettings(
                newSettings.getBruteForceLimit(),
                newSettings.getPortScanLimit(),
                newSettings.getFloodLimit(),
                newSettings.getLargeTransferMb(),
                newSettings.isLiveStreamEnabled(),
                newSettings.getLiveStreamBatchSize()
            );
            persistSettingsLocked();
        } finally {
            lock.writeLock().unlock();
        }
    }
}
