package com.cyberguard.repository;

import com.cyberguard.model.Admin;
import com.cyberguard.model.Alert;
import com.cyberguard.model.AlertStatus;
import com.cyberguard.model.LogRecord;
import com.cyberguard.model.SocSettings;
import com.cyberguard.model.ThreatIntelRecord;
import com.cyberguard.model.ThreatSeverity;
import com.cyberguard.util.DatabaseUtil;
import com.cyberguard.util.SecurityUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

/**
 * JDBC/MySQL repository implementation using PreparedStatement and try-with-resources.
 */
public class JdbcRepository implements
        LogRepository, AlertRepository, BlacklistRepository, AdminRepository,
        ThreatIntelRepository, SettingsRepository {

    public JdbcRepository() {
        ensureDefaultAdmin();
    }

    @Override
    public Optional<Admin> findAdminByUsername(String username) {
        if (username == null) return Optional.empty();
        String sql = "SELECT id, username, password_hash, full_name, role FROM admins WHERE username = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Admin(
                        rs.getInt("id"), rs.getString("username"),
                        rs.getString("password_hash"), rs.getString("full_name"), rs.getString("role")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Database error querying admin account: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public void ensureDefaultAdmin() {
        String[][] defaults = {
            {"Bhumi", SecurityUtil.sha256("hii123"), "Bhumi", "SOC_ADMIN"},
            {"Ishika", SecurityUtil.sha256("hey123"), "Ishika", "SOC_ADMIN"}
        };
        String sql = "INSERT IGNORE INTO admins (username, password_hash, full_name, role) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (String[] acc : defaults) {
                ps.setString(1, acc[0]);
                ps.setString(2, acc[1]);
                ps.setString(3, acc[2]);
                ps.setString(4, acc[3]);
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (SQLException e) {
            throw new IllegalStateException("Database error ensuring default admins: " + e.getMessage(), e);
        }
    }

    @Override
    public List<LogRecord> findAllLogs() {
        List<LogRecord> list = new ArrayList<>();
        String sql = "SELECT id, log_timestamp, source_ip, destination_ip, destination_port, protocol, activity_type, bytes_transferred, traffic_status, data_origin FROM network_logs ORDER BY id ASC";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("log_timestamp");
                list.add(new LogRecord(
                    rs.getInt("id"),
                    ts != null ? ts.toLocalDateTime() : LocalDateTime.now(),
                    rs.getString("source_ip"),
                    rs.getString("destination_ip"),
                    rs.getInt("destination_port"),
                    rs.getString("protocol"),
                    rs.getString("activity_type"),
                    rs.getLong("bytes_transferred"),
                    rs.getString("traffic_status"),
                    rs.getString("data_origin")
                ));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Database error reading network logs: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public void saveLog(LogRecord record) {
        String sql = "INSERT INTO network_logs (log_timestamp, source_ip, destination_ip, destination_port, protocol, activity_type, bytes_transferred, traffic_status, data_origin) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setTimestamp(1, Timestamp.valueOf(record.getTimestamp()));
            ps.setString(2, record.getSourceIp());
            ps.setString(3, record.getDestinationIp());
            ps.setInt(4, record.getDestinationPort());
            ps.setString(5, record.getProtocol());
            ps.setString(6, record.getActivityType());
            ps.setLong(7, record.getBytesTransferred());
            ps.setString(8, record.getTrafficStatus());
            ps.setString(9, record.getDataOrigin());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) record.setId(keys.getInt(1));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Database error saving network log: " + e.getMessage(), e);
        }
    }

    @Override
    public void saveAllLogs(List<LogRecord> records) {
        if (records == null || records.isEmpty()) return;
        String sql = "INSERT INTO network_logs (log_timestamp, source_ip, destination_ip, destination_port, protocol, activity_type, bytes_transferred, traffic_status, data_origin) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (LogRecord record : records) {
                    ps.setTimestamp(1, Timestamp.valueOf(record.getTimestamp()));
                    ps.setString(2, record.getSourceIp());
                    ps.setString(3, record.getDestinationIp());
                    ps.setInt(4, record.getDestinationPort());
                    ps.setString(5, record.getProtocol());
                    ps.setString(6, record.getActivityType());
                    ps.setLong(7, record.getBytesTransferred());
                    ps.setString(8, record.getTrafficStatus());
                    ps.setString(9, record.getDataOrigin());
                    ps.addBatch();
                }
                ps.executeBatch();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Database error batch-saving logs: " + e.getMessage(), e);
        }
    }

    @Override
    public void clearAllLogs() {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM network_logs")) {
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Database error clearing network logs: " + e.getMessage(), e);
        }
    }

    @Override
    public void clearSimulatedLogs() {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM network_logs WHERE data_origin = 'SIMULATED'")) {
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Database error clearing simulated logs: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean isStorageHealthy() {
        return DatabaseUtil.isAvailable();
    }

    @Override
    public List<Alert> findAllAlerts() {
        List<Alert> list = new ArrayList<>();
        String sql = "SELECT id, source_ip, threat_category, severity, risk_score, detection_timestamp, description, recommended_action, status, assigned_to, investigation_notes, resolved_timestamp, resolved_by, activity_history FROM security_alerts ORDER BY id ASC";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapAlert(rs));
        } catch (SQLException e) {
            throw new IllegalStateException("Database error reading alerts: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public Optional<Alert> findAlertById(int id) {
        String sql = "SELECT id, source_ip, threat_category, severity, risk_score, detection_timestamp, description, recommended_action, status, assigned_to, investigation_notes, resolved_timestamp, resolved_by, activity_history FROM security_alerts WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapAlert(rs));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Database error finding alert: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    private Alert mapAlert(ResultSet rs) throws SQLException {
        Timestamp detected = rs.getTimestamp("detection_timestamp");
        Timestamp resolved = rs.getTimestamp("resolved_timestamp");
        String histRaw = rs.getString("activity_history");
        List<String> hist = (histRaw == null || histRaw.isEmpty()) ? null : Arrays.asList(histRaw.split("\n"));
        return new Alert(
            rs.getInt("id"),
            rs.getString("source_ip"),
            rs.getString("threat_category"),
            ThreatSeverity.fromString(rs.getString("severity")),
            rs.getInt("risk_score"),
            detected != null ? detected.toLocalDateTime() : LocalDateTime.now(),
            rs.getString("description"),
            rs.getString("recommended_action"),
            AlertStatus.fromString(rs.getString("status")),
            rs.getString("assigned_to"),
            rs.getString("investigation_notes"),
            resolved != null ? resolved.toLocalDateTime() : null,
            rs.getString("resolved_by"),
            hist
        );
    }

    @Override
    public void saveAllAlerts(List<Alert> alerts) {
        if (alerts == null || alerts.isEmpty()) return;
        String sql = "INSERT INTO security_alerts (source_ip, threat_category, severity, risk_score, detection_timestamp, description, recommended_action, status, assigned_to, investigation_notes, resolved_timestamp, resolved_by, activity_history) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                for (Alert a : alerts) {
                    ps.setString(1, a.getSourceIp());
                    ps.setString(2, a.getThreatCategory());
                    ps.setString(3, a.getSeverity().name());
                    ps.setInt(4, a.getRiskScore());
                    ps.setTimestamp(5, Timestamp.valueOf(a.getDetectionTimestamp()));
                    ps.setString(6, a.getDescription());
                    ps.setString(7, a.getRecommendedAction());
                    ps.setString(8, a.getStatus().name());
                    ps.setString(9, a.getAssignedTo());
                    ps.setString(10, a.getInvestigationNotes());
                    if (a.getResolvedTimestamp() != null) ps.setTimestamp(11, Timestamp.valueOf(a.getResolvedTimestamp()));
                    else ps.setNull(11, Types.TIMESTAMP);
                    if (a.getResolvedBy() != null) ps.setString(12, a.getResolvedBy());
                    else ps.setNull(12, Types.VARCHAR);
                    ps.setString(13, String.join("\n", a.getActivityHistory()));
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) a.setId(keys.getInt(1));
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Database error saving alerts: " + e.getMessage(), e);
        }
    }

    @Override
    public void updateAlert(Alert alert) {
        String sql = "UPDATE security_alerts SET severity = ?, status = ?, assigned_to = ?, investigation_notes = ?, resolved_timestamp = ?, resolved_by = ?, activity_history = ? WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, alert.getSeverity().name());
            ps.setString(2, alert.getStatus().name());
            ps.setString(3, alert.getAssignedTo());
            ps.setString(4, alert.getInvestigationNotes());
            if (alert.getResolvedTimestamp() != null) ps.setTimestamp(5, Timestamp.valueOf(alert.getResolvedTimestamp()));
            else ps.setNull(5, Types.TIMESTAMP);
            ps.setString(6, alert.getResolvedBy());
            ps.setString(7, String.join("\n", alert.getActivityHistory()));
            ps.setInt(8, alert.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Database error updating alert: " + e.getMessage(), e);
        }
    }

    @Override
    public void clearAllAlerts() {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM security_alerts")) {
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Database error clearing alerts: " + e.getMessage(), e);
        }
    }

    @Override
    public Set<String> findAllBlacklistedIps() {
        Set<String> ips = new TreeSet<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT ip_address FROM blacklisted_ips ORDER BY ip_address ASC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) ips.add(rs.getString("ip_address"));
        } catch (SQLException e) {
            throw new IllegalStateException("Database error reading blacklist: " + e.getMessage(), e);
        }
        return ips;
    }

    @Override
    public boolean addBlacklistedIp(String ip) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement("INSERT IGNORE INTO blacklisted_ips (ip_address) VALUES (?)")) {
            ps.setString(1, ip.trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Database error adding blacklisted IP: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean removeBlacklistedIp(String ip) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM blacklisted_ips WHERE ip_address = ?")) {
            ps.setString(1, ip.trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Database error removing blacklisted IP: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean isBlacklisted(String ip) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM blacklisted_ips WHERE ip_address = ? LIMIT 1")) {
            ps.setString(1, ip.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Database error checking blacklist: " + e.getMessage(), e);
        }
    }

    @Override
    public List<ThreatIntelRecord> findAllIntel() {
        List<ThreatIntelRecord> list = new ArrayList<>();
        String sql = "SELECT ip_address, reputation, threat_category, risk_level, risk_score, source_feed, notes, first_seen, last_seen FROM threat_intel ORDER BY risk_score DESC";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Timestamp f = rs.getTimestamp("first_seen");
                Timestamp l = rs.getTimestamp("last_seen");
                list.add(new ThreatIntelRecord(
                    rs.getString("ip_address"),
                    rs.getString("reputation"),
                    rs.getString("threat_category"),
                    ThreatSeverity.fromString(rs.getString("risk_level")),
                    rs.getInt("risk_score"),
                    rs.getString("source_feed"),
                    rs.getString("notes"),
                    f != null ? f.toLocalDateTime() : LocalDateTime.now(),
                    l != null ? l.toLocalDateTime() : LocalDateTime.now()
                ));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Database error reading threat intel: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public Optional<ThreatIntelRecord> findIntelByIp(String ip) {
        return findAllIntel().stream().filter(r -> r.getIpAddress().equals(ip)).findFirst();
    }

    @Override
    public void saveIntel(ThreatIntelRecord r) {
        String sql = "REPLACE INTO threat_intel (ip_address, reputation, threat_category, risk_level, risk_score, source_feed, notes, first_seen, last_seen) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, r.getIpAddress());
            ps.setString(2, r.getReputation());
            ps.setString(3, r.getThreatCategory());
            ps.setString(4, r.getRiskLevel().name());
            ps.setInt(5, r.getRiskScore());
            ps.setString(6, r.getSourceFeed());
            ps.setString(7, r.getNotes());
            ps.setTimestamp(8, Timestamp.valueOf(r.getFirstSeen()));
            ps.setTimestamp(9, Timestamp.valueOf(r.getLastSeen()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Database error saving threat intel: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean removeIntel(String ip) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM threat_intel WHERE ip_address = ?")) {
            ps.setString(1, ip.trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Database error removing threat intel: " + e.getMessage(), e);
        }
    }

    @Override
    public SocSettings loadSettings() {
        String sql = "SELECT brute_force_limit, port_scan_limit, flood_limit, large_transfer_mb, live_stream_enabled, live_stream_batch FROM soc_settings WHERE id = 1";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new SocSettings(
                    rs.getInt("brute_force_limit"),
                    rs.getInt("port_scan_limit"),
                    rs.getInt("flood_limit"),
                    rs.getInt("large_transfer_mb"),
                    rs.getBoolean("live_stream_enabled"),
                    rs.getInt("live_stream_batch")
                );
            }
        } catch (SQLException ignored) {
        }
        return new SocSettings();
    }

    @Override
    public void saveSettings(SocSettings s) {
        String sql = "REPLACE INTO soc_settings (id, brute_force_limit, port_scan_limit, flood_limit, large_transfer_mb, live_stream_enabled, live_stream_batch) VALUES (1, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, s.getBruteForceLimit());
            ps.setInt(2, s.getPortScanLimit());
            ps.setInt(3, s.getFloodLimit());
            ps.setInt(4, s.getLargeTransferMb());
            ps.setBoolean(5, s.isLiveStreamEnabled());
            ps.setInt(6, s.getLiveStreamBatchSize());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Database error saving settings: " + e.getMessage(), e);
        }
    }
}
