package com.cyberguard.controller;

import com.cyberguard.model.SocSettings;
import com.cyberguard.repository.RepositoryManager;
import com.cyberguard.repository.SettingsRepository;
import com.cyberguard.service.AlertService;
import com.cyberguard.service.AuthService;
import com.cyberguard.service.BlacklistService;
import com.cyberguard.service.LogService;
import com.cyberguard.util.DatabaseUtil;
import com.cyberguard.util.HttpUtil;
import com.cyberguard.util.ValidationUtil;
import com.cyberguard.view.LayoutView;
import com.cyberguard.view.SettingsView;
import com.cyberguard.view.SystemView;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.util.Map;

/**
 * Handles System Health Monitor (/system) and Settings (/settings).
 */
public class SystemController {
    private final RepositoryManager repositoryManager;
    private final AuthService authService;
    private final LogService logService;
    private final AlertService alertService;
    private final BlacklistService blacklistService;
    private final SettingsRepository settingsRepository;
    private final int workerThreads;

    public SystemController(
            RepositoryManager repositoryManager,
            AuthService authService,
            LogService logService,
            AlertService alertService,
            BlacklistService blacklistService,
            SettingsRepository settingsRepository,
            int workerThreads) {
        this.repositoryManager = repositoryManager;
        this.authService = authService;
        this.logService = logService;
        this.alertService = alertService;
        this.blacklistService = blacklistService;
        this.settingsRepository = settingsRepository;
        this.workerThreads = workerThreads;
    }

    public void showSystemPage(HttpExchange ex, String username, String msg, boolean isError) throws IOException {
        Runtime rt = Runtime.getRuntime();
        long usedMb = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);
        long maxMb = rt.maxMemory() / (1024 * 1024);
        long uptimeSeconds = ManagementFactory.getRuntimeMXBean().getUptime() / 1000L;

        boolean storageHealthy = repositoryManager.getLogRepository().isStorageHealthy();
        boolean engineHealthy = alertService.getDetectorEngineName() != null;
        boolean serverHealthy = true;

        String body = SystemView.render(
            serverHealthy,
            engineHealthy,
            storageHealthy,
            repositoryManager.getStorageModeLabel(),
            repositoryManager.getStorageDetail(),
            repositoryManager.isJdbcActive(),
            authService.getActiveSessionCount(),
            workerThreads,
            usedMb,
            maxMb,
            logService.getAllLogs().size(),
            alertService.getAllAlertsNewestFirst().size(),
            blacklistService.getAllBlacklistedIps().size(),
            alertService.getLastScanTimestamp(),
            alertService.getTotalScansRun(),
            uptimeSeconds
        );
        String html = LayoutView.render(
            "System Health",
            "system",
            msg,
            isError,
            body,
            username,
            alertService.countActiveAlerts(),
            alertService.countActiveCriticalThreats()
        );
        HttpUtil.send(ex, 200, "text/html", html);
    }

    public void showSettingsPage(HttpExchange ex, String username, String msg, boolean isError) throws IOException {
        String body = SettingsView.render(
            settingsRepository.loadSettings(),
            repositoryManager.getStorageModeLabel(),
            repositoryManager.getStorageDetail()
        );
        String html = LayoutView.render(
            "Settings",
            "settings",
            msg,
            isError,
            body,
            username,
            alertService.countActiveAlerts(),
            alertService.countActiveCriticalThreats()
        );
        HttpUtil.send(ex, 200, "text/html", html);
    }

    public void handleSaveSettings(HttpExchange ex) throws IOException {
        Map<String, String> f = HttpUtil.parseFormOrQuery(HttpUtil.readBody(ex));
        SocSettings s = new SocSettings(
            ValidationUtil.parseIntOrDefault(f.get("bruteForceLimit"), 5),
            ValidationUtil.parseIntOrDefault(f.get("portScanLimit"), 6),
            ValidationUtil.parseIntOrDefault(f.get("floodLimit"), 15),
            ValidationUtil.parseIntOrDefault(f.get("largeTransferMb"), 50),
            Boolean.parseBoolean(f.getOrDefault("liveStreamEnabled", "false")),
            ValidationUtil.parseIntOrDefault(f.get("liveStreamBatchSize"), 4)
        );
        settingsRepository.saveSettings(s);
        HttpUtil.redirectWithFlash(ex, "/settings", "Detection thresholds and telemetry settings saved.", false);
    }

    public void handleReloadDb(HttpExchange ex) throws IOException {
        DatabaseUtil.reloadConfig();
        boolean available = DatabaseUtil.isAvailable();
        HttpUtil.redirectWithFlash(
            ex,
            "/settings",
            DatabaseUtil.getStatusMessage(),
            !available && DatabaseUtil.isConfiguredEnabled()
        );
    }

    public void handleClearAlerts(HttpExchange ex) throws IOException {
        alertService.clearAllAlerts();
        HttpUtil.redirectWithFlash(ex, "/settings", "All persisted alerts and history cleared.", false);
    }
}
