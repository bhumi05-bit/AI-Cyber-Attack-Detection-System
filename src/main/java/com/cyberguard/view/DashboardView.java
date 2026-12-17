package com.cyberguard.view;

import com.cyberguard.model.Alert;
import com.cyberguard.model.LogRecord;
import com.cyberguard.model.ReportSummary;
import com.cyberguard.model.ReportSummary.ProtocolStats;
import com.cyberguard.model.ReportSummary.TrendBucket;
import com.cyberguard.util.ValidationUtil;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Dark Navy & Cyan Security Operations Center Overview Dashboard (/dashboard).
 */
public final class DashboardView {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("dd MMM HH:mm:ss");

    private DashboardView() {
    }

    public static String render(
            ReportSummary summary,
            List<LogRecord> recentLogs,
            List<Alert> recentAlerts,
            Set<String> blacklist,
            long highCriticalOpenCount,
            String storageMode,
            boolean storageHealthy,
            LocalDateTime lastScan,
            int totalScans,
            String engineName,
            String adminUsername) {

        String user = ValidationUtil.isBlank(adminUsername) ? "admin" : adminUsername;
        String scanText = lastScan == null ? "No scan executed yet" : "Last scan " + lastScan.format(TIME_FMT);
        StringBuilder sb = new StringBuilder();

        // Header
        sb.append("<section class='page-header'><div>")
          .append("<h2>Security Operations Center</h2>")
          .append("<p>Operator: <b>").append(ValidationUtil.escapeHtml(user))
          .append("</b> &middot; ").append(ValidationUtil.escapeHtml(scanText))
          .append(" &middot; Traffic Volume: <b>").append(ValidationUtil.formatBytes(summary.getTotalTrafficBytes()))
          .append("</b> (").append(summary.getRealEventsCount()).append(" real / ")
          .append(summary.getSimulatedEventsCount()).append(" simulated)</p>")
          .append("</div><div class='header-actions'>")
          .append("<form method='post' action='/analyze' style='margin:0'><button type='submit' style='margin-top:0'>Run Threat Detection</button></form>")
          .append("<form method='post' action='/sample' style='margin:0'><button type='submit' class='ghost' style='margin-top:0'>Load Sample Telemetry</button></form>")
          .append("<a class='btn sage' style='margin-top:0' href='/simulation'>Simulation Lab</a>")
          .append("</div></section>");

        // 7 Core Dashboard KPIs (connected to real data)
        sb.append("<section class='kpi-grid-7'>")
          .append(kpiCard("Total Network Records", summary.getTotalLogsAnalyzed(),
              summary.getRealEventsCount() + " real / " + summary.getSimulatedEventsCount() + " simulated", "", iconLogs()))
          .append(kpiCard("Unique IP Addresses", summary.getTotalUniqueIps(),
              "Distinct source hosts observed", "", iconIps()))
          .append(kpiCard("Open Security Alerts", summary.getUnresolvedAlerts(),
              summary.getInvestigatingAlerts() + " investigating", summary.getUnresolvedAlerts() > 0 ? "crit-top" : "", iconAlerts()))
          .append(kpiCard("High / Critical Threats", highCriticalOpenCount,
              summary.getCriticalAlerts() + " critical severity total", highCriticalOpenCount > 0 ? "crit-top" : "", iconCritical()))
          .append(kpiCard("Total Threats Detected", summary.getTotalAlertsGenerated(),
              "Across " + totalScans + " detection scan(s)", "", iconThreats()))
          .append(kpiCard("Resolved Alerts", summary.getResolvedAlerts(),
              "Verified & closed incidents", "ok-top", iconResolved()))
          .append(kpiCard("Blacklisted IPs", blacklist.size(),
              "Active watchlist indicators", "", iconShield()))
          .append(kpiCard("System Health", storageHealthy ? 100 : 50,
              ValidationUtil.escapeHtml(storageMode), storageHealthy ? "ok-top" : "crit-top", iconHealth()))
          .append("</section>");

        // Row 1: Network Activity Timeline + Threat Distribution Doughnut Chart
        sb.append("<section class='split-60-40'>")
          .append(renderNetworkTimelineCard(summary))
          .append(renderThreatDistributionDoughnut(summary))
          .append("</section>");

        // Row 2: Threat Severity Analysis + Protocol Distribution Chart
        sb.append("<section class='split-50-50'>")
          .append(renderSeverityAnalysisCard(summary))
          .append(renderProtocolDistributionCard(summary))
          .append("</section>");

        // Row 3: Recent Security Events + Top Suspicious IPs & Engine Status
        sb.append("<section class='split-60-40'>")
          .append(renderRecentSecurityEventsCard(recentAlerts, recentLogs, blacklist))
          .append(renderTopIpsAndEngineCard(summary.getTopSuspiciousIps(), blacklist, engineName, storageMode, storageHealthy, lastScan))
          .append("</section>");

        return sb.toString();
    }

    private static String kpiCard(String label, long value, String desc, String topClass, String svg) {
        String displayVal = label.equals("System Health") ? (value == 100 ? "HEALTHY" : "DEGRADED") : String.valueOf(value);
        String iconTone = topClass.contains("crit") ? "red" : topClass.contains("ok") ? "green" : "";
        return "<div class='kpi-card " + topClass + "'>"
            + "<div class='kpi-top'><span class='kpi-label'>" + ValidationUtil.escapeHtml(label) + "</span>"
            + "<div class='kpi-icon " + iconTone + "'>" + svg + "</div></div>"
            + "<div class='kpi-value'>" + displayVal + "</div>"
            + "<div class='kpi-desc'>" + ValidationUtil.escapeHtml(desc) + "</div></div>";
    }

    private static String renderNetworkTimelineCard(ReportSummary summary) {
        List<TrendBucket> trend = summary.getTrafficTrend();
        StringBuilder sb = new StringBuilder();
        sb.append("<div class='surface-card'><div class='card-head'><div><h3>Network Activity Timeline</h3>")
          .append("<p class='card-sub'>Total events vs suspicious traffic across telemetry windows</p></div>")
          .append("<a class='btn sm ghost' href='/monitoring'>Live Monitor</a></div>");

        if (trend.isEmpty()) {
            sb.append(LayoutView.emptyState("No Network Activity Yet",
                "Add logs, import CSV data, or run a simulation to populate the timeline.",
                "/add", "Add Network Logs")).append("</div>");
            return sb.toString();
        }

        int w = 600, h = 215, padL = 38, padR = 16, padT = 18, padB = 32;
        int plotW = w - padL - padR;
        int plotH = h - padT - padB;
        long maxVal = trend.stream().mapToLong(TrendBucket::eventCount).max().orElse(1L);
        if (maxVal < 1) maxVal = 1;

        StringBuilder areaPts = new StringBuilder();
        StringBuilder linePts = new StringBuilder();
        StringBuilder suspPts = new StringBuilder();
        StringBuilder dots = new StringBuilder();
        StringBuilder xLabels = new StringBuilder();

        int n = trend.size();
        for (int i = 0; i < n; i++) {
            TrendBucket b = trend.get(i);
            double x = n == 1 ? padL + plotW / 2.0 : padL + (i * (double) plotW) / (n - 1);
            double yTot = padT + plotH - ((double) b.eventCount() / maxVal) * plotH;
            double ySusp = padT + plotH - ((double) b.suspiciousCount() / maxVal) * plotH;
            if (i == 0) areaPts.append(String.format(Locale.US, "%.1f,%d ", x, padT + plotH));
            areaPts.append(String.format(Locale.US, "%.1f,%.1f ", x, yTot));
            if (i == n - 1) areaPts.append(String.format(Locale.US, "%.1f,%d ", x, padT + plotH));
            linePts.append(String.format(Locale.US, "%.1f,%.1f ", x, yTot));
            suspPts.append(String.format(Locale.US, "%.1f,%.1f ", x, ySusp));

            String tip = ValidationUtil.escapeHtml(b.label() + ": " + b.eventCount() + " total, " + b.suspiciousCount() + " flagged");
            dots.append(String.format(Locale.US, "<circle cx='%.1f' cy='%.1f' r='4.5' fill='var(--cyan)' stroke='var(--bg-inset)' stroke-width='2' data-tip='%s' style='cursor:pointer'/>", x, yTot, tip));
            if (b.suspiciousCount() > 0) {
                dots.append(String.format(Locale.US, "<circle cx='%.1f' cy='%.1f' r='4' fill='#EF4444' stroke='var(--bg-inset)' stroke-width='1.5' data-tip='%s'/>", x, ySusp, tip));
            }
            xLabels.append(String.format(Locale.US, "<text x='%.1f' y='%d' text-anchor='middle' fill='var(--muted)' font-size='10.5'>%s</text>",
                x, h - 8, ValidationUtil.escapeHtml(b.label())));
        }

        sb.append("<svg viewBox='0 0 ").append(w).append(" ").append(h).append("' style='width:100%;height:auto;display:block'>")
          .append("<line x1='").append(padL).append("' y1='").append(padT).append("' x2='").append(w - padR).append("' y2='").append(padT).append("' stroke='rgba(148,163,184,0.18)'/>")
          .append("<line x1='").append(padL).append("' y1='").append(padT + plotH / 2).append("' x2='").append(w - padR).append("' y2='").append(padT + plotH / 2).append("' stroke='rgba(148,163,184,0.18)'/>")
          .append("<line x1='").append(padL).append("' y1='").append(padT + plotH).append("' x2='").append(w - padR).append("' y2='").append(padT + plotH).append("' stroke='rgba(148,163,184,0.32)'/>")
          .append("<text x='").append(padL - 8).append("' y='").append(padT + 4).append("' text-anchor='end' fill='var(--muted)' font-size='10.5'>").append(maxVal).append("</text>")
          .append("<text x='").append(padL - 8).append("' y='").append(padT + plotH + 4).append("' text-anchor='end' fill='var(--muted)' font-size='10.5'>0</text>");

        if (n > 1) {
            sb.append("<polygon fill='rgba(22,203,234,0.12)' points='").append(areaPts).append("'/>")
              .append("<polyline fill='none' stroke='var(--cyan)' stroke-width='2.4' points='").append(linePts).append("'/>")
              .append("<polyline fill='none' stroke='#EF4444' stroke-width='2' stroke-dasharray='5 4' points='").append(suspPts).append("'/>");
        }
        sb.append(dots).append(xLabels).append("</svg>")
          .append("<div style='display:flex;gap:18px;font-size:12px;color:var(--muted);margin-top:8px'>")
          .append("<span><i class='dot' style='background:var(--cyan);margin-right:6px'></i>Total Events</span>")
          .append("<span><i class='dot' style='background:#EF4444;margin-right:6px'></i>Flagged / Suspicious</span>")
          .append("</div></div>");
        return sb.toString();
    }

    private static String renderThreatDistributionDoughnut(ReportSummary summary) {
        Map<String, Long> cats = summary.getAlertsByCategory();
        long total = cats.values().stream().mapToLong(Long::longValue).sum();
        StringBuilder sb = new StringBuilder();
        sb.append("<div class='surface-card'><div class='card-head'><div><h3>Threat Distribution Doughnut</h3>")
          .append("<p class='card-sub'>Detected alerts by attack category</p></div>")
          .append("<a class='btn sm ghost' href='/reports'>Reports</a></div>");

        if (cats.isEmpty() || total == 0) {
            sb.append(LayoutView.emptyState("No Threats Flagged Yet",
                "Run threat detection to visualize attack category proportions.",
                "/detection", "Run Detection")).append("</div>");
            return sb.toString();
        }

        String[] palette = {"#16CBEA", "#2563EB", "#14B8A6", "#F59E0B", "#EF4444", "#38BDF8"};
        double circ = 2.0 * Math.PI * 62.0;
        double offset = 0;

        StringBuilder slices = new StringBuilder();
        StringBuilder legend = new StringBuilder();
        int idx = 0;
        for (Map.Entry<String, Long> e : cats.entrySet()) {
            long val = e.getValue();
            String color = palette[idx % palette.length];
            idx++;
            double len = (val * circ) / total;
            String tip = ValidationUtil.escapeHtml(e.getKey() + ": " + val + " alert(s)");
            slices.append(String.format(Locale.US,
                "<circle cx='84' cy='84' r='62' fill='none' stroke='%s' stroke-width='18' stroke-dasharray='%.2f %.2f' stroke-dashoffset='%.2f' data-tip='%s' style='cursor:pointer'/>",
                color, len, circ - len, -offset, tip));
            offset += len;
            long pct = Math.round((val * 100.0) / total);
            legend.append("<div class='legend-row'><span class='legend-left'><i class='dot' style='background:")
                  .append(color).append("'></i>").append(ValidationUtil.escapeHtml(e.getKey()))
                  .append("</span><span><b>").append(val).append("</b> <span style='color:var(--muted)'>(")
                  .append(pct).append("%)</span></span></div>");
        }

        sb.append("<div class='chart-wrap'><div class='donut-box'>")
          .append("<svg viewBox='0 0 168 168' width='168' height='168' style='transform:rotate(-90deg)'>")
          .append("<circle cx='84' cy='84' r='62' fill='none' stroke='rgba(148,163,184,0.12)' stroke-width='18'/>")
          .append(slices)
          .append("</svg><div class='donut-center'><b>").append(total).append("</b><span>Threats</span></div></div>")
          .append("<div class='legend'>").append(legend).append("</div></div></div>");
        return sb.toString();
    }

    private static String renderSeverityAnalysisCard(ReportSummary summary) {
        Map<String, Long> sev = summary.getAlertsBySeverity();
        long total = sev.values().stream().mapToLong(Long::longValue).sum();
        StringBuilder sb = new StringBuilder();
        sb.append("<div class='surface-card'><div class='card-head'><div><h3>Threat Severity Analysis</h3>")
          .append("<p class='card-sub'>Critical, High, Medium, and Low alert breakdown</p></div>")
          .append("<a class='btn sm ghost' href='/alerts'>Alerts</a></div>");

        if (total == 0) {
            sb.append(LayoutView.emptyState("No Severity Breakdown", "Run detection to populate severity counts.", "/detection", "Open Engine"))
              .append("</div>");
            return sb.toString();
        }

        long max = sev.values().stream().mapToLong(Long::longValue).max().orElse(1L);
        if (max == 0) max = 1;
        sb.append("<div class='bar-list'>")
          .append(sevRow("CRITICAL", sev.getOrDefault("CRITICAL", 0L), max, total, "#EF4444"))
          .append(sevRow("HIGH", sev.getOrDefault("HIGH", 0L), max, total, "#F97316"))
          .append(sevRow("MEDIUM", sev.getOrDefault("MEDIUM", 0L), max, total, "#F59E0B"))
          .append(sevRow("LOW", sev.getOrDefault("LOW", 0L), max, total, "#10B981"))
          .append("</div></div>");
        return sb.toString();
    }

    private static String sevRow(String label, long val, long max, long total, String color) {
        long pctBar = val == 0 ? 0 : Math.max(6L, (val * 100L) / max);
        long pctTot = total == 0 ? 0 : Math.round((val * 100.0) / total);
        return "<div data-tip='" + label + ": " + val + " (" + pctTot + "%)'><div class='bar-item-head'><span>"
            + label + "</span><span>" + val + " (" + pctTot + "%)</span></div>"
            + "<div class='bar-track'><div class='bar-fill' style='width:" + pctBar + "%;background:" + color + "'></div></div></div>";
    }

    private static String renderProtocolDistributionCard(ReportSummary summary) {
        List<ProtocolStats> protocols = summary.getProtocolStats();
        StringBuilder sb = new StringBuilder();
        sb.append("<div class='surface-card'><div class='card-head'><div><h3>Protocol Distribution Chart</h3>")
          .append("<p class='card-sub'>Network traffic categorized by transport/application protocol</p></div>")
          .append("<a class='btn sm ghost' href='/logs'>Activity Logs</a></div>");

        if (protocols.isEmpty()) {
            sb.append(LayoutView.emptyState("No Protocol Data", "Ingest network records to view protocol distribution.", "/add", "Add Logs"))
              .append("</div>");
            return sb.toString();
        }

        long max = protocols.stream().mapToLong(ProtocolStats::getRequestCount).max().orElse(1L);
        if (max == 0) max = 1;
        String[] colors = {"#16CBEA", "#14B8A6", "#38BDF8", "#2563EB", "#F59E0B"};
        sb.append("<div class='bar-list'>");
        int idx = 0;
        for (ProtocolStats ps : protocols) {
            long pct = Math.max(6L, (ps.getRequestCount() * 100L) / max);
            String color = colors[idx % colors.length];
            idx++;
            String tip = ValidationUtil.escapeHtml(ps.getProtocol() + ": " + ps.getRequestCount()
                + " reqs, " + ValidationUtil.formatBytes(ps.getTotalBytes()));
            sb.append("<div data-tip='").append(tip).append("'><div class='bar-item-head'><span>")
              .append(ValidationUtil.escapeHtml(ps.getProtocol())).append("</span><span>")
              .append(ps.getRequestCount()).append(" reqs &middot; ").append(ValidationUtil.formatBytes(ps.getTotalBytes()))
              .append("</span></div><div class='bar-track'><div class='bar-fill' style='width:")
              .append(pct).append("%;background:").append(color).append("'></div></div></div>");
        }
        sb.append("</div></div>");
        return sb.toString();
    }

    private static String renderRecentSecurityEventsCard(List<Alert> alerts, List<LogRecord> logs, Set<String> blacklist) {
        StringBuilder sb = new StringBuilder();
        sb.append("<div class='surface-card'><div class='card-head'><div><h3>Recent Security Events</h3>")
          .append("<p class='card-sub'>Latest detected threats &amp; flagged network records</p></div>")
          .append("<a class='btn sm ghost' href='/investigations'>IP Investigation</a></div>");

        if (alerts.isEmpty() && logs.isEmpty()) {
            sb.append(LayoutView.emptyState("No Recent Security Events",
                "Load sample telemetry or run a simulation to observe live SOC events.", "/simulation", "Simulation Lab"))
              .append("</div>");
            return sb.toString();
        }

        sb.append("<table><thead><tr><th>Time</th><th>Event / Category</th><th>Source IP</th><th>Risk / Sev</th><th>Status</th><th></th></tr></thead><tbody>");
        int alertMax = Math.min(5, alerts.size());
        for (int i = 0; i < alertMax; i++) {
            Alert a = alerts.get(i);
            sb.append("<tr><td>").append(a.getDetectionTimestamp().format(TIME_FMT)).append("</td>")
              .append("<td><b>").append(ValidationUtil.escapeHtml(a.getThreatCategory())).append("</b><br><span class='mono' style='color:var(--muted)'>")
              .append(a.getFormattedAlertCode()).append("</span></td>")
              .append("<td class='mono'><a href='/investigations?ip=").append(ValidationUtil.escapeHtml(a.getSourceIp())).append("'>")
              .append(ValidationUtil.escapeHtml(a.getSourceIp())).append("</a></td>")
              .append("<td>").append(LayoutView.severityBadge(a.getSeverity().name())).append(" <span class='risk-pill'>").append(a.getRiskScore()).append("</span></td>")
              .append("<td>").append(LayoutView.statusBadge(a.getStatus().name())).append("</td>")
              .append("<td><a class='btn sm ghost' href='/investigations?id=").append(a.getId()).append("'>Inspect</a></td></tr>");
        }
        int logMax = Math.min(3, logs.size());
        for (int i = 0; i < logMax; i++) {
            LogRecord r = logs.get(i);
            boolean bl = blacklist.contains(r.getSourceIp());
            sb.append("<tr><td>").append(r.getTimestamp().format(TIME_FMT)).append("</td>")
              .append("<td><code>").append(ValidationUtil.escapeHtml(r.getActivityType())).append("</code> &rarr; ")
              .append(r.getDestinationPort()).append("/").append(ValidationUtil.escapeHtml(r.getProtocol())).append("</td>")
              .append("<td class='mono'><a href='/investigations?ip=").append(ValidationUtil.escapeHtml(r.getSourceIp())).append("'>")
              .append(ValidationUtil.escapeHtml(r.getSourceIp())).append("</a></td>")
              .append("<td>").append(LayoutView.statusBadge(bl ? "BLOCKED" : r.getTrafficStatus())).append("</td>")
              .append("<td>").append(LayoutView.statusBadge(r.getDataOrigin())).append("</td>")
              .append("<td><a class='btn sm ghost' href='/investigations?ip=").append(ValidationUtil.escapeHtml(r.getSourceIp())).append("'>IP Info</a></td></tr>");
        }
        sb.append("</tbody></table></div>");
        return sb.toString();
    }

    private static String renderTopIpsAndEngineCard(
            List<Map.Entry<String, Long>> topIps,
            Set<String> blacklist,
            String engineName,
            String storageMode,
            boolean storageHealthy,
            LocalDateTime lastScan) {

        StringBuilder sb = new StringBuilder();
        sb.append("<div style='display:flex;flex-direction:column;gap:22px'>");

        sb.append("<div class='surface-card' style='margin-bottom:0'><div class='card-head'><div><h3>Top Suspicious IPs</h3>")
          .append("<p class='card-sub'>Click an IP to open IP Investigation</p></div>")
          .append("<a class='btn sm ghost' href='/threat-intel'>Threat Intel</a></div>");

        if (topIps.isEmpty()) {
            sb.append(LayoutView.emptyState("No Suspicious IPs", "Run detection to rank offending hosts.", "/detection", "Scan Logs"));
        } else {
            sb.append("<table><thead><tr><th>IP Address</th><th>Alerts</th><th>Status</th></tr></thead><tbody>");
            int limit = Math.min(5, topIps.size());
            for (int i = 0; i < limit; i++) {
                var e = topIps.get(i);
                boolean bl = blacklist.contains(e.getKey());
                sb.append("<tr><td class='mono'><a href='/investigations?ip=").append(ValidationUtil.escapeHtml(e.getKey())).append("'><b>")
                  .append(ValidationUtil.escapeHtml(e.getKey())).append("</b></a></td>")
                  .append("<td><span class='b HIGH'>").append(e.getValue()).append("</span></td>")
                  .append("<td>").append(bl ? "<span class='b CRITICAL'>BLACKLISTED</span>" : "<span class='b MONITORED'>WATCH</span>").append("</td></tr>");
            }
            sb.append("</tbody></table>");
        }
        sb.append("</div>");

        String scanStr = lastScan == null ? "Pending" : lastScan.format(TIME_FMT);
        sb.append("<div class='surface-card' style='margin-bottom:0'><div class='card-head'><div><h3>Engine &amp; Storage Status</h3>")
          .append("<p class='card-sub'>").append(ValidationUtil.escapeHtml(engineName)).append("</p></div>")
          .append("<a class='btn sm ghost' href='/system'>Health</a></div>")
          .append("<ul class='rule-list'>")
          .append("<li><div><b>Last Scan</b><div class='card-sub'>").append(ValidationUtil.escapeHtml(scanStr)).append("</div></div><span class='b LOW'>ACTIVE</span></li>")
          .append("<li><div><b>Storage</b><div class='card-sub'>").append(ValidationUtil.escapeHtml(storageMode)).append("</div></div><span class='b ")
          .append(storageHealthy ? "LOW'>HEALTHY" : "CRITICAL'>DEGRADED").append("</span></li>")
          .append("</ul></div></div>");
        return sb.toString();
    }

    private static String iconLogs() { return "<svg width='17' height='17' viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2'><path d='M4 6h16M4 12h16M4 18h10'/></svg>"; }
    private static String iconIps() { return "<svg width='17' height='17' viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2'><circle cx='12' cy='12' r='9'/><line x1='2' y1='12' x2='22' y2='12'/></svg>"; }
    private static String iconAlerts() { return "<svg width='17' height='17' viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2'><path d='M18 8a6 6 0 0 0-12 0c0 7-3 9-3 9h18s-3-2-3-9'/><path d='M13.73 21a2 2 0 0 1-3.46 0'/></svg>"; }
    private static String iconCritical() { return "<svg width='17' height='17' viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2'><path d='M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z'/><line x1='12' y1='9' x2='12' y2='13'/><line x1='12' y1='17' x2='12.01' y2='17'/></svg>"; }
    private static String iconThreats() { return "<svg width='17' height='17' viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2'><polygon points='13 2 3 14 12 14 11 22 21 10 12 10 13 2'/></svg>"; }
    private static String iconResolved() { return "<svg width='17' height='17' viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2'><path d='M22 11.08V12a10 10 0 1 1-5.93-9.14'/><polyline points='22 4 12 14.01 9 11.01'/></svg>"; }
    private static String iconShield() { return "<svg width='17' height='17' viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2'><path d='M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z'/></svg>"; }
    private static String iconHealth() { return "<svg width='17' height='17' viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2'><polyline points='22 12 18 12 15 21 9 3 6 12 2 12'/></svg>"; }
}
