package com.cyberguard.controller;

import com.cyberguard.model.Alert;
import com.cyberguard.model.LogRecord;
import com.cyberguard.model.ReportSummary;
import com.cyberguard.repository.RepositoryManager;
import com.cyberguard.service.AlertService;
import com.cyberguard.service.BlacklistService;
import com.cyberguard.service.LogService;
import com.cyberguard.service.ReportService;
import com.cyberguard.util.HttpUtil;
import com.cyberguard.view.DashboardView;
import com.cyberguard.view.LayoutView;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Handles the Overview Dashboard (/ and /dashboard) and sample telemetry loader (/sample).
 */
public class DashboardController {
    private final LogService logService;
    private final AlertService alertService;
    private final BlacklistService blacklistService;
    private final ReportService reportService;
    private final RepositoryManager repositoryManager;

    public DashboardController(
            LogService logService,
            AlertService alertService,
            BlacklistService blacklistService,
            ReportService reportService,
            RepositoryManager repositoryManager) {
        this.logService = logService;
        this.alertService = alertService;
        this.blacklistService = blacklistService;
        this.reportService = reportService;
        this.repositoryManager = repositoryManager;
    }

    public void showDashboard(HttpExchange ex, String username, String msg, boolean isError) throws IOException {
        ReportSummary summary = reportService.generateSummary();
        List<LogRecord> recentLogs = logService.getAllLogs().stream()
            .sorted(Comparator.comparingInt(LogRecord::getId).reversed())
            .limit(8)
            .collect(Collectors.toList());
        List<Alert> recentAlerts = alertService.getAllAlertsNewestFirst().stream()
            .limit(8)
            .collect(Collectors.toList());

        String body = DashboardView.render(
            summary,
            recentLogs,
            recentAlerts,
            blacklistService.getAllBlacklistedIps(),
            alertService.countActiveHighOrCriticalThreats(),
            repositoryManager.getStorageModeLabel(),
            repositoryManager.getLogRepository().isStorageHealthy(),
            alertService.getLastScanTimestamp(),
            alertService.getTotalScansRun(),
            alertService.getDetectorEngineName(),
            username
        );

        String html = LayoutView.render(
            "Overview Dashboard",
            "dashboard",
            msg,
            isError,
            body,
            username,
            alertService.countActiveAlerts(),
            alertService.countActiveCriticalThreats()
        );
        HttpUtil.send(ex, 200, "text/html", html);
    }

    public void handleLoadSample(HttpExchange ex) throws IOException {
        int added = logService.loadSampleData();
        HttpUtil.redirectWithFlash(
            ex,
            "/dashboard",
            "Loaded " + added + " simulated sample telemetry records. Run Threat Detection to analyze them.",
            false
        );
    }
}
