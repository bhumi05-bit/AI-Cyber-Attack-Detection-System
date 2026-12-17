package com.cyberguard.repository;

import com.cyberguard.util.DatabaseUtil;

/**
 * Selects and exposes the active persistence provider (MySQL JDBC or FileRepository).
 */
public class RepositoryManager {
    private final LogRepository logRepository;
    private final AlertRepository alertRepository;
    private final BlacklistRepository blacklistRepository;
    private final AdminRepository adminRepository;
    private final ThreatIntelRepository threatIntelRepository;
    private final SettingsRepository settingsRepository;
    private final boolean jdbcActive;
    private final String storageModeLabel;
    private final String storageDetail;

    public RepositoryManager() {
        this(new FileRepository());
    }

    public RepositoryManager(FileRepository fileRepository) {
        boolean useJdbc = false;
        JdbcRepository jdbcRepo = null;
        if (DatabaseUtil.isAvailable()) {
            try {
                jdbcRepo = new JdbcRepository();
                useJdbc = true;
            } catch (RuntimeException ex) {
                useJdbc = false;
            }
        }
        if (useJdbc && jdbcRepo != null) {
            this.logRepository = jdbcRepo;
            this.alertRepository = jdbcRepo;
            this.blacklistRepository = jdbcRepo;
            this.adminRepository = jdbcRepo;
            this.threatIntelRepository = jdbcRepo;
            this.settingsRepository = jdbcRepo;
            this.jdbcActive = true;
            this.storageModeLabel = "MySQL JDBC";
            this.storageDetail = DatabaseUtil.getStatusMessage();
        } else {
            this.logRepository = fileRepository;
            this.alertRepository = fileRepository;
            this.blacklistRepository = fileRepository;
            this.adminRepository = fileRepository;
            this.threatIntelRepository = fileRepository;
            this.settingsRepository = fileRepository;
            this.jdbcActive = false;
            this.storageModeLabel = "File Persistence (data/*.dat)";
            this.storageDetail = DatabaseUtil.getStatusMessage() + " | Directory: " + fileRepository.getDataDirectory();
        }
    }

    public LogRepository getLogRepository() { return logRepository; }
    public AlertRepository getAlertRepository() { return alertRepository; }
    public BlacklistRepository getBlacklistRepository() { return blacklistRepository; }
    public AdminRepository getAdminRepository() { return adminRepository; }
    public ThreatIntelRepository getThreatIntelRepository() { return threatIntelRepository; }
    public SettingsRepository getSettingsRepository() { return settingsRepository; }
    public boolean isJdbcActive() { return jdbcActive; }
    public String getStorageModeLabel() { return storageModeLabel; }
    public String getStorageDetail() { return storageDetail; }
}
