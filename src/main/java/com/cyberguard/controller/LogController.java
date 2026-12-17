package com.cyberguard.controller;

import com.cyberguard.model.LogRecord;
import com.cyberguard.service.AlertService;
import com.cyberguard.service.BlacklistService;
import com.cyberguard.service.LogService;
import com.cyberguard.service.LogService.CsvImportResult;
import com.cyberguard.util.HttpUtil;
import com.cyberguard.util.ValidationUtil;
import com.cyberguard.view.LayoutView;
import com.cyberguard.view.LogView;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Handles /add, /upload, /logs, /logs/export, and /clear network log routes.
 */
public class LogController {
    private final LogService logService;
    private final AlertService alertService;
    private final BlacklistService blacklistService;

    public LogController(LogService logService, AlertService alertService, BlacklistService blacklistService) {
        this.logService = logService;
        this.alertService = alertService;
        this.blacklistService = blacklistService;
    }

    public void showAddPage(HttpExchange ex, String username, String msg, boolean isError) throws IOException {
        String body = LogView.renderAddPage(blacklistService.getAllBlacklistedIps());
        String html = LayoutView.render(
            "Add Network Logs",
            "logs",
            msg,
            isError,
            body,
            username,
            alertService.countActiveAlerts(),
            alertService.countActiveCriticalThreats()
        );
        HttpUtil.send(ex, 200, "text/html", html);
    }

    public void handleAddLog(HttpExchange ex) throws IOException {
        Map<String, String> form = HttpUtil.parseFormOrQuery(HttpUtil.readBody(ex));
        String error = logService.addLog(
            form.getOrDefault("ip", ""),
            form.getOrDefault("dstIp", "10.0.1.10"),
            form.getOrDefault("port", ""),
            form.getOrDefault("protocol", "TCP"),
            form.getOrDefault("action", ""),
            form.getOrDefault("bytes", "0"),
            "REAL"
        );
        if (error == null) {
            HttpUtil.redirectWithFlash(ex, "/add", "Real network log record added and persisted.", false);
        } else {
            HttpUtil.redirectWithFlash(ex, "/add", error, true);
        }
    }

    public void handleCsvUpload(HttpExchange ex) throws IOException {
        Map<String, String> form = HttpUtil.parseFormOrQuery(HttpUtil.readBody(ex));
        CsvImportResult result = logService.importCsv(form.getOrDefault("csv", ""));
        if (result.accepted() == 0 && !result.errors().isEmpty()) {
            HttpUtil.redirectWithFlash(
                ex,
                "/add",
                "CSV import rejected (" + result.rejected() + " invalid row(s)): " + result.errors().get(0),
                true
            );
        } else if (result.rejected() > 0) {
            String detail = result.errors().isEmpty() ? "" : " (" + result.errors().get(0) + ")";
            HttpUtil.redirectWithFlash(
                ex,
                "/add",
                "Imported " + result.accepted() + " record(s), rejected " + result.rejected() + detail,
                false
            );
        } else {
            HttpUtil.redirectWithFlash(
                ex,
                "/add",
                "Successfully imported " + result.accepted() + " CSV log record(s).",
                false
            );
        }
    }

    public void showLogsPage(HttpExchange ex, Map<String, String> query, String username, String msg, boolean isError) throws IOException {
        String ip = query.getOrDefault("ip", "");
        String proto = query.getOrDefault("protocol", "ALL");
        String activity = query.getOrDefault("activity", "ALL");
        String origin = query.getOrDefault("origin", "ALL");
        String sort = query.getOrDefault("sort", "newest");
        int page = ValidationUtil.parseIntOrDefault(query.get("page"), 1);

        List<LogRecord> logs = logService.searchAndFilter(ip, proto, activity, origin, sort);
        String body = LogView.renderLogsPage(logs, blacklistService.getAllBlacklistedIps(), ip, proto, activity, origin, sort, page);
        String html = LayoutView.render(
            "Network Activity Logs",
            "logs",
            msg,
            isError,
            body,
            username,
            alertService.countActiveAlerts(),
            alertService.countActiveCriticalThreats()
        );
        HttpUtil.send(ex, 200, "text/html", html);
    }

    public void exportLogsCsv(HttpExchange ex) throws IOException {
        String csv = logService.exportAsCsv(logService.getAllLogs());
        HttpUtil.sendDownload(ex, "cyberguard_network_logs.csv", "text/csv", csv);
    }

    public void handleClearLogs(HttpExchange ex) throws IOException {
        logService.clearAllLogs();
        HttpUtil.redirectWithFlash(ex, "/logs", "All persisted network logs cleared.", false);
    }
}
