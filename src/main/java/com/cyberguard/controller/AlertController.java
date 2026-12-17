package com.cyberguard.controller;

import com.cyberguard.model.Alert;
import com.cyberguard.repository.SettingsRepository;
import com.cyberguard.service.AlertService;
import com.cyberguard.service.BlacklistService;
import com.cyberguard.service.LogService;
import com.cyberguard.util.HttpUtil;
import com.cyberguard.util.ValidationUtil;
import com.cyberguard.view.AlertView;
import com.cyberguard.view.LayoutView;
import com.cyberguard.view.ThreatDetectionView;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Handles /detection, /analyze, /alerts, /history, /resolve, and /alerts/resolve-all routes.
 */
public class AlertController {
    private final AlertService alertService;
    private final LogService logService;
    private final BlacklistService blacklistService;
    private final SettingsRepository settingsRepository;

    public AlertController(
            AlertService alertService,
            LogService logService,
            BlacklistService blacklistService,
            SettingsRepository settingsRepository) {
        this.alertService = alertService;
        this.logService = logService;
        this.blacklistService = blacklistService;
        this.settingsRepository = settingsRepository;
    }

    public void showDetectionPage(HttpExchange ex, String username, String msg, boolean isError) throws IOException {
        List<Alert> latest = alertService.getAllAlertsNewestFirst();
        if (latest.size() > 10) latest = latest.subList(0, 10);

        String body = ThreatDetectionView.render(
            logService.getAllLogs().size(),
            alertService.countActiveAlerts(),
            blacklistService.getAllBlacklistedIps().size(),
            alertService.getTotalScansRun(),
            alertService.getLastScanTimestamp(),
            alertService.getDetectorEngineName(),
            settingsRepository.loadSettings(),
            latest
        );
        String html = LayoutView.render(
            "Threat Detection Engine",
            "detection",
            msg,
            isError,
            body,
            username,
            alertService.countActiveAlerts(),
            alertService.countActiveCriticalThreats()
        );
        HttpUtil.send(ex, 200, "text/html", html);
    }

    public void handleRunDetection(HttpExchange ex) throws IOException {
        int newAlerts = alertService.runDetection();
        if (newAlerts > 0) {
            HttpUtil.redirectWithFlash(ex, "/alerts", "Threat detection complete: " + newAlerts + " new security alert(s) generated.", false);
        } else {
            HttpUtil.redirectWithFlash(ex, "/alerts", "Threat detection complete: no new unflagged threats found.", false);
        }
    }

    public void showAlertsPage(HttpExchange ex, Map<String, String> query, String username, String msg, boolean isError) throws IOException {
        String status = query.getOrDefault("status", "OPEN");
        String severity = query.getOrDefault("severity", "ALL");
        String category = query.getOrDefault("category", "ALL");
        String search = query.getOrDefault("q", "");
        String fromDate = query.getOrDefault("from", "");
        String toDate = query.getOrDefault("to", "");

        List<Alert> alerts = alertService.filterAlerts(status, severity, category, search, fromDate, toDate);
        String body = AlertView.render(false, alerts, alertService.getDistinctCategories(), status, severity, category, search, fromDate, toDate);
        String html = LayoutView.render(
            "Security Alerts",
            "alerts",
            msg,
            isError,
            body,
            username,
            alertService.countActiveAlerts(),
            alertService.countActiveCriticalThreats()
        );
        HttpUtil.send(ex, 200, "text/html", html);
    }

    public void showHistoryPage(HttpExchange ex, Map<String, String> query, String username, String msg, boolean isError) throws IOException {
        String status = query.getOrDefault("status", "ALL");
        String severity = query.getOrDefault("severity", "ALL");
        String category = query.getOrDefault("category", "ALL");
        String search = query.getOrDefault("q", "");
        String fromDate = query.getOrDefault("from", "");
        String toDate = query.getOrDefault("to", "");

        List<Alert> history = alertService.filterAlerts(status, severity, category, search, fromDate, toDate);
        String body = AlertView.render(true, history, alertService.getDistinctCategories(), status, severity, category, search, fromDate, toDate);
        String html = LayoutView.render(
            "Attack History",
            "history",
            msg,
            isError,
            body,
            username,
            alertService.countActiveAlerts(),
            alertService.countActiveCriticalThreats()
        );
        HttpUtil.send(ex, 200, "text/html", html);
    }

    public void handleResolveAlert(HttpExchange ex, String username) throws IOException {
        Map<String, String> form = HttpUtil.parseFormOrQuery(HttpUtil.readBody(ex));
        int id = ValidationUtil.parseIntOrDefault(form.get("id"), -1);
        boolean resolved = id > 0 && alertService.resolveAlert(id, username);
        if (resolved) {
            HttpUtil.redirectWithFlash(ex, "/alerts", "Alert #" + id + " marked as RESOLVED.", false);
        } else {
            HttpUtil.redirectWithFlash(ex, "/alerts", "Alert could not be resolved or was already closed.", true);
        }
    }

    public void handleResolveAll(HttpExchange ex, String username) throws IOException {
        int count = alertService.resolveAllActive(username);
        HttpUtil.redirectWithFlash(ex, "/alerts", "Resolved " + count + " open security alert(s).", false);
    }
}
