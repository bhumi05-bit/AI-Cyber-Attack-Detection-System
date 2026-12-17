package com.cyberguard.controller;

import com.cyberguard.model.Alert;
import com.cyberguard.model.ReportSummary;
import com.cyberguard.service.AlertService;
import com.cyberguard.service.ReportService;
import com.cyberguard.util.HttpUtil;
import com.cyberguard.util.PdfReportUtil;
import com.cyberguard.view.LayoutView;
import com.cyberguard.view.ReportView;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.List;

/**
 * Handles Reports & Analytics (/reports) plus CSV and PDF exports.
 */
public class ReportController {
    private final ReportService reportService;
    private final AlertService alertService;

    public ReportController(ReportService reportService, AlertService alertService) {
        this.reportService = reportService;
        this.alertService = alertService;
    }

    public void showReportsPage(HttpExchange ex, String username, String msg, boolean isError) throws IOException {
        ReportSummary summary = reportService.generateSummary();
        List<Alert> alerts = alertService.getAllAlertsNewestFirst();
        String body = ReportView.render(summary, alerts);
        String html = LayoutView.render(
            "Reports & Analytics",
            "reports",
            msg,
            isError,
            body,
            username,
            alertService.countActiveAlerts(),
            alertService.countActiveCriticalThreats()
        );
        HttpUtil.send(ex, 200, "text/html", html);
    }

    public void exportCsvReport(HttpExchange ex) throws IOException {
        ReportSummary summary = reportService.generateSummary();
        List<Alert> alerts = alertService.getAllAlertsNewestFirst();
        String csv = reportService.exportReportCsv(summary, alerts);
        HttpUtil.sendDownload(ex, "cyberguard_soc_report.csv", "text/csv", csv);
    }

    public void exportPdfReport(HttpExchange ex) throws IOException {
        ReportSummary summary = reportService.generateSummary();
        List<Alert> alerts = alertService.getAllAlertsNewestFirst();
        byte[] pdf = PdfReportUtil.generateSocReportPdf(summary, alerts);
        HttpUtil.sendBinaryDownload(ex, "cyberguard_soc_report.pdf", "application/pdf", pdf);
    }
}
