package com.cyberguard.controller;

import com.cyberguard.service.AlertService;
import com.cyberguard.service.BlacklistService;
import com.cyberguard.util.HttpUtil;
import com.cyberguard.view.BlacklistView;
import com.cyberguard.view.LayoutView;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Map;

/**
 * Handles IP Blacklist management routes (/blacklist and /blacklist/remove).
 */
public class BlacklistController {
    private final BlacklistService blacklistService;
    private final AlertService alertService;

    public BlacklistController(BlacklistService blacklistService, AlertService alertService) {
        this.blacklistService = blacklistService;
        this.alertService = alertService;
    }

    public void showBlacklistPage(HttpExchange ex, String username, String msg, boolean isError) throws IOException {
        String body = BlacklistView.render(
            blacklistService.getAllBlacklistedIps(),
            blacklistService.getHitCountsByIp()
        );
        String html = LayoutView.render(
            "IP Blacklist Management",
            "blacklist",
            msg,
            isError,
            body,
            username,
            alertService.countActiveAlerts(),
            alertService.countActiveCriticalThreats()
        );
        HttpUtil.send(ex, 200, "text/html", html);
    }

    public void handleAddIp(HttpExchange ex) throws IOException {
        Map<String, String> form = HttpUtil.parseFormOrQuery(HttpUtil.readBody(ex));
        String ip = form.getOrDefault("ip", "");
        String returnTo = form.getOrDefault("returnTo", "/blacklist");
        if (!"/add".equals(returnTo) && !"/blacklist".equals(returnTo)) {
            returnTo = "/blacklist";
        }
        String err = blacklistService.addIp(ip);
        if (err == null) {
            HttpUtil.redirectWithFlash(ex, returnTo, "IP " + ip.trim() + " added to blacklist.", false);
        } else {
            HttpUtil.redirectWithFlash(ex, returnTo, err, true);
        }
    }

    public void handleRemoveIp(HttpExchange ex) throws IOException {
        Map<String, String> form = HttpUtil.parseFormOrQuery(HttpUtil.readBody(ex));
        String ip = form.getOrDefault("ip", "");
        boolean removed = blacklistService.removeIp(ip);
        if (removed) {
            HttpUtil.redirectWithFlash(ex, "/blacklist", "IP " + ip.trim() + " removed from blacklist.", false);
        } else {
            HttpUtil.redirectWithFlash(ex, "/blacklist", "IP address not found in blacklist.", true);
        }
    }
}
