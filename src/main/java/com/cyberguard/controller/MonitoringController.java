package com.cyberguard.controller;

import com.cyberguard.model.LogRecord;
import com.cyberguard.model.SocSettings;
import com.cyberguard.repository.SettingsRepository;
import com.cyberguard.service.AlertService;
import com.cyberguard.service.BlacklistService;
import com.cyberguard.service.LogService;
import com.cyberguard.util.HttpUtil;
import com.cyberguard.view.LayoutView;
import com.cyberguard.view.MonitoringView;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Handles Live Network Monitoring (/monitoring, /monitoring/stream, /monitoring/toggle).
 */
public class MonitoringController {
    private final LogService logService;
    private final AlertService alertService;
    private final BlacklistService blacklistService;
    private final SettingsRepository settingsRepository;

    public MonitoringController(
            LogService logService,
            AlertService alertService,
            BlacklistService blacklistService,
            SettingsRepository settingsRepository) {
        this.logService = logService;
        this.alertService = alertService;
        this.blacklistService = blacklistService;
        this.settingsRepository = settingsRepository;
    }

    public void showMonitoringPage(HttpExchange ex, String username, String msg, boolean isError) throws IOException {
        SocSettings settings = settingsRepository.loadSettings();
        Set<String> blacklist = blacklistService.getAllBlacklistedIps();
        if (settings.isLiveStreamEnabled()) {
            logService.generateLiveTelemetryBatch(settings.getLiveStreamBatchSize(), blacklist);
        }

        List<LogRecord> latest = logService.getAllLogs().stream()
            .sorted(Comparator.comparingInt(LogRecord::getId).reversed())
            .limit(35)
            .collect(Collectors.toList());

        String body = MonitoringView.render(latest, blacklist, settings);
        String html = LayoutView.render(
            "Live Network Monitoring",
            "monitoring",
            msg,
            isError,
            body,
            username,
            alertService.countActiveAlerts(),
            alertService.countActiveCriticalThreats()
        );
        HttpUtil.send(ex, 200, "text/html", html);
    }

    public void handleStreamBatch(HttpExchange ex) throws IOException {
        SocSettings settings = settingsRepository.loadSettings();
        List<LogRecord> batch = logService.generateLiveTelemetryBatch(
            settings.getLiveStreamBatchSize(),
            blacklistService.getAllBlacklistedIps()
        );
        HttpUtil.redirectWithFlash(
            ex,
            "/monitoring",
            "Ingested " + batch.size() + " simulated live network event(s) into repository.",
            false
        );
    }

    public void handleToggleStream(HttpExchange ex) throws IOException {
        SocSettings settings = settingsRepository.loadSettings();
        settings.setLiveStreamEnabled(!settings.isLiveStreamEnabled());
        settingsRepository.saveSettings(settings);
        HttpUtil.redirectWithFlash(
            ex,
            "/monitoring",
            settings.isLiveStreamEnabled() ? "Controlled live auto-stream enabled." : "Controlled live auto-stream paused.",
            false
        );
    }
}
