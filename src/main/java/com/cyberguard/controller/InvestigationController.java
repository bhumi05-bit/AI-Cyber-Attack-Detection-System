package com.cyberguard.controller;

import com.cyberguard.model.Alert;
import com.cyberguard.model.LogRecord;
import com.cyberguard.model.ThreatIntelRecord;
import com.cyberguard.repository.ThreatIntelRepository;
import com.cyberguard.service.AlertService;
import com.cyberguard.service.AlertService.IpProfile;
import com.cyberguard.service.BlacklistService;
import com.cyberguard.util.HttpUtil;
import com.cyberguard.util.ValidationUtil;
import com.cyberguard.view.InvestigationView;
import com.cyberguard.view.LayoutView;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Handles Incident & IP Investigation Centre routes (/investigations, /investigations/update,
 * /investigations/quick, and /investigations/blacklist).
 */
public class InvestigationController {
    private final AlertService alertService;
    private final BlacklistService blacklistService;
    private final ThreatIntelRepository intelRepository;

    public InvestigationController(
            AlertService alertService,
            BlacklistService blacklistService,
            ThreatIntelRepository intelRepository) {
        this.alertService = alertService;
        this.blacklistService = blacklistService;
        this.intelRepository = intelRepository;
    }

    public void showInvestigationPage(HttpExchange ex, Map<String, String> query, String username, String msg, boolean isError) throws IOException {
        List<Alert> allAlerts = alertService.getAllAlertsNewestFirst();
        int requestedId = ValidationUtil.parseIntOrDefault(query.get("id"), -1);
        String requestedIp = query.getOrDefault("ip", "").trim();

        Alert selected = null;
        if (requestedId > 0) {
            selected = alertService.findAlertById(requestedId).orElse(null);
        } else if (!requestedIp.isEmpty()) {
            List<Alert> ipAlerts = alertService.getAlertsForIp(requestedIp);
            if (!ipAlerts.isEmpty()) {
                selected = ipAlerts.get(0);
            }
        } else if (!allAlerts.isEmpty()) {
            selected = allAlerts.get(0);
        }

        String targetIp = !requestedIp.isEmpty()
            ? requestedIp
            : (selected != null ? selected.getSourceIp() : "");

        List<LogRecord> relatedLogs = targetIp.isEmpty() ? List.of() : alertService.getLogsForIp(targetIp);
        IpProfile ipProfile = targetIp.isEmpty() ? null : alertService.buildIpProfile(targetIp);
        boolean isBlacklisted = !targetIp.isEmpty() && blacklistService.isBlacklisted(targetIp);
        Optional<ThreatIntelRecord> intelRecord = targetIp.isEmpty()
            ? Optional.empty()
            : intelRepository.findIntelByIp(targetIp);

        String body = InvestigationView.render(
            allAlerts, selected, targetIp, ipProfile, isBlacklisted, intelRecord.orElse(null), relatedLogs);
        String html = LayoutView.render(
            "Incident & IP Investigation",
            "investigations",
            msg,
            isError,
            body,
            username,
            alertService.countActiveAlerts(),
            alertService.countActiveCriticalThreats()
        );
        HttpUtil.send(ex, 200, "text/html", html);
    }

    public void handleUpdate(HttpExchange ex, String username) throws IOException {
        Map<String, String> form = HttpUtil.parseFormOrQuery(HttpUtil.readBody(ex));
        int id = ValidationUtil.parseIntOrDefault(form.get("id"), -1);
        boolean ok = id > 0 && alertService.updateInvestigation(
            id,
            form.getOrDefault("severity", "HIGH"),
            form.getOrDefault("status", "INVESTIGATING"),
            form.getOrDefault("assignedTo", username),
            form.getOrDefault("notes", ""),
            username
        );
        if (ok) {
            HttpUtil.redirectWithFlash(ex, "/investigations?id=" + id, "Incident #" + id + " investigation updated.", false);
        } else {
            HttpUtil.redirectWithFlash(ex, "/investigations", "Unable to locate incident for update.", true);
        }
    }

    public void handleQuickAction(HttpExchange ex, String username) throws IOException {
        Map<String, String> form = HttpUtil.parseFormOrQuery(HttpUtil.readBody(ex));
        int id = ValidationUtil.parseIntOrDefault(form.get("id"), -1);
        String action = form.getOrDefault("action", "INVESTIGATING").toUpperCase();
        Alert existing = alertService.findAlertById(id).orElse(null);
        if (existing == null) {
            HttpUtil.redirectWithFlash(ex, "/investigations", "Incident not found.", true);
            return;
        }
        if ("RESOLVED".equals(action)) {
            alertService.resolveAlert(id, username);
            HttpUtil.redirectWithFlash(ex, "/investigations?id=" + id, "Incident #" + id + " marked as RESOLVED.", false);
        } else {
            alertService.updateInvestigation(
                id,
                existing.getSeverity().name(),
                "INVESTIGATING",
                "Unassigned".equals(existing.getAssignedTo()) ? username : existing.getAssignedTo(),
                "",
                username
            );
            HttpUtil.redirectWithFlash(ex, "/investigations?id=" + id, "Incident #" + id + " marked as INVESTIGATING.", false);
        }
    }

    public void handleToggleBlacklist(HttpExchange ex) throws IOException {
        Map<String, String> form = HttpUtil.parseFormOrQuery(HttpUtil.readBody(ex));
        String ip = form.getOrDefault("ip", "").trim();
        String mode = form.getOrDefault("mode", "add");
        if (!ValidationUtil.isValidIp(ip)) {
            HttpUtil.redirectWithFlash(ex, "/investigations", "Invalid IPv4 address for blacklist update.", true);
            return;
        }
        String encodedIp = URLEncoder.encode(ip, StandardCharsets.UTF_8);
        if ("remove".equalsIgnoreCase(mode)) {
            blacklistService.removeIp(ip);
            HttpUtil.redirectWithFlash(ex, "/investigations?ip=" + encodedIp, "Removed " + ip + " from blacklist.", false);
        } else {
            blacklistService.addIp(ip);
            HttpUtil.redirectWithFlash(ex, "/investigations?ip=" + encodedIp, "Added " + ip + " to IP blacklist.", false);
        }
    }
}
