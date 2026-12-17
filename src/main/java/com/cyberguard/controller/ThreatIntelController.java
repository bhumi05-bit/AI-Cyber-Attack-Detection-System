package com.cyberguard.controller;

import com.cyberguard.service.AlertService;
import com.cyberguard.service.ThreatIntelService;
import com.cyberguard.util.HttpUtil;
import com.cyberguard.view.LayoutView;
import com.cyberguard.view.ThreatIntelView;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Map;

/**
 * Handles Threat Intelligence Centre routes (/threat-intel, /threat-intel/add, /threat-intel/delete).
 */
public class ThreatIntelController {
    private final ThreatIntelService intelService;
    private final AlertService alertService;

    public ThreatIntelController(ThreatIntelService intelService, AlertService alertService) {
        this.intelService = intelService;
        this.alertService = alertService;
    }

    public void showIntelPage(HttpExchange ex, Map<String, String> query, String username, String msg, boolean isError) throws IOException {
        String q = query.getOrDefault("q", "");
        String risk = query.getOrDefault("risk", "ALL");

        String body = ThreatIntelView.render(
            intelService.searchIntel(q, risk),
            intelService.getAlertCountsByIp(),
            intelService.getBlacklistedIps(),
            q,
            risk
        );
        String html = LayoutView.render(
            "Threat Intelligence Centre",
            "threat-intel",
            msg,
            isError,
            body,
            username,
            alertService.countActiveAlerts(),
            alertService.countActiveCriticalThreats()
        );
        HttpUtil.send(ex, 200, "text/html", html);
    }

    public void handleSaveIntel(HttpExchange ex) throws IOException {
        Map<String, String> form = HttpUtil.parseFormOrQuery(HttpUtil.readBody(ex));
        String err = intelService.addOrUpdateIntel(
            form.getOrDefault("ip", ""),
            form.getOrDefault("reputation", "SUSPICIOUS"),
            form.getOrDefault("category", ""),
            form.getOrDefault("riskLevel", "HIGH"),
            form.getOrDefault("riskScore", "75"),
            form.getOrDefault("notes", "")
        );
        if (err == null) {
            HttpUtil.redirectWithFlash(ex, "/threat-intel", "Threat intelligence indicator saved.", false);
        } else {
            HttpUtil.redirectWithFlash(ex, "/threat-intel", err, true);
        }
    }

    public void handleDeleteIntel(HttpExchange ex) throws IOException {
        Map<String, String> form = HttpUtil.parseFormOrQuery(HttpUtil.readBody(ex));
        boolean removed = intelService.deleteIntel(form.getOrDefault("ip", ""));
        if (removed) {
            HttpUtil.redirectWithFlash(ex, "/threat-intel", "Threat intelligence indicator removed.", false);
        } else {
            HttpUtil.redirectWithFlash(ex, "/threat-intel", "Indicator not found.", true);
        }
    }
}
