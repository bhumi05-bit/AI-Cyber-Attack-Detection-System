package com.cyberguard.view;

import com.cyberguard.model.Alert;
import com.cyberguard.model.ReportSummary;
import com.cyberguard.model.ReportSummary.ProtocolStats;
import com.cyberguard.util.ValidationUtil;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Reports & Analytics (/reports) - Executive Summary Strip, Stream Charts, Tables, CSV & PDF Exports.
 */
public final class ReportView {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");

    private ReportView() {
    }

    public static String render(ReportSummary summary, List<Alert> recentAlerts) {
        long totalAlerts = summary.getTotalAlertsGenerated();
        long resolvedPct = totalAlerts == 0 ? 0 : Math.round((summary.getResolvedAlerts() * 100.0) / totalAlerts);

        StringBuilder sb = new StringBuilder();
        sb.append("<section class='page-header'><div><h2>Reports &amp; Analytics</h2>")
          .append("<p>Live security intelligence aggregated using Java Stream API &amp; Collectors.</p></div>")
          .append("<div class='header-actions'>")
          .append("<a class='btn' style='margin-top:0' href='/reports/export/csv'>Export CSV Report</a>")
          .append("<a class='btn sage' style='margin-top:0' href='/reports/export/pdf'>Export PDF Report</a>")
          .append("</div></section>");

        // Unified 4-cell metric bar
        sb.append("<section class='metric-strip' style='grid-template-columns:repeat(4,minmax(0,1fr))'>")
          .append(cell("Total Events Analyzed", String.valueOf(summary.getTotalLogsAnalyzed()), summary.getRealEventsCount() + " real / " + summary.getSimulatedEventsCount() + " simulated", ""))
          .append(cell("Threats Detected", String.valueOf(totalAlerts), summary.getCriticalAlerts() + " critical severity", summary.getCriticalAlerts() > 0 ? "crit" : ""))
          .append(cell("Resolution Rate", resolvedPct + "%", summary.getResolvedAlerts() + " resolved / " + summary.getUnresolvedAlerts() + " open", "ok"))
          .append(cell("Total Traffic Volume", ValidationUtil.formatBytes(summary.getTotalTrafficBytes()), summary.getTotalUniqueIps() + " unique source IPs", ""))
          .append("</section>");

        sb.append("<section class='split-50-50'>")
          .append(barCard("Threat Severity Breakdown", "Aggregated via Collectors.groupingBy", summary.getAlertsBySeverity(), true))
          .append(barCard("Alerts by Attack Category", "Sorted descending by Stream count", summary.getAlertsByCategory(), false))
          .append("</section>");

        sb.append("<section class='split-50-50'>");

        sb.append("<div class='surface-card'><div class='card-head'><div><h3>Most Frequently Flagged IP Addresses</h3>")
          .append("<p class='card-sub'>Ranked by total alerts generated</p></div></div>");
        if (summary.getTopSuspiciousIps().isEmpty()) {
            sb.append(LayoutView.emptyState("No Flagged IPs", "Run threat detection to rank suspicious IPs.", "/detection", "Run Detection"));
        } else {
            sb.append("<table><thead><tr><th>Rank</th><th>Source IP</th><th>Alerts</th></tr></thead><tbody>");
            int rank = 1;
            for (Map.Entry<String, Long> e : summary.getTopSuspiciousIps()) {
                sb.append("<tr><td class='mono'>#").append(rank++).append("</td>")
                  .append("<td class='mono'><b>").append(ValidationUtil.escapeHtml(e.getKey())).append("</b></td>")
                  .append("<td><span class='b HIGH'>").append(e.getValue()).append("</span></td></tr>");
            }
            sb.append("</tbody></table>");
        }
        sb.append("</div>");

        sb.append("<div class='surface-card'><div class='card-head'><div><h3>Incident Resolution &amp; Protocols</h3>")
          .append("<p class='card-sub'>Lifecycle progress and protocol traffic breakdown</p></div></div>")
          .append("<div class='bar-list' style='margin-bottom:20px'>")
          .append(progressRow("Resolved Incidents", summary.getResolvedAlerts(), Math.max(1L, totalAlerts), "#10B981"))
          .append(progressRow("Investigating", summary.getInvestigatingAlerts(), Math.max(1L, totalAlerts), "#F59E0B"))
          .append(progressRow("Open / Unresolved Total", summary.getUnresolvedAlerts(), Math.max(1L, totalAlerts), "#EF4444"))
          .append("</div>");

        if (summary.getProtocolStats().isEmpty()) {
            sb.append("<p class='card-sub'>No protocol statistics available yet.</p>");
        } else {
            sb.append("<table><thead><tr><th>Protocol</th><th>Requests</th><th>Unique IPs</th><th>Volume</th></tr></thead><tbody>");
            for (ProtocolStats ps : summary.getProtocolStats()) {
                sb.append("<tr><td><b>").append(ValidationUtil.escapeHtml(ps.getProtocol())).append("</b></td>")
                  .append("<td>").append(ps.getRequestCount()).append("</td>")
                  .append("<td>").append(ps.getUniqueIps()).append("</td>")
                  .append("<td>").append(ValidationUtil.formatBytes(ps.getTotalBytes())).append("</td></tr>");
            }
            sb.append("</tbody></table>");
        }
        sb.append("</div></section>");

        sb.append("<div class='surface-card'><div class='card-head'><div><h3>Detection History Snapshot</h3>")
          .append("<p class='card-sub'>Included in CSV &amp; PDF exports</p></div></div>");
        if (recentAlerts.isEmpty()) {
            sb.append(LayoutView.emptyState("No Detection History", "No security alerts have been generated yet.", "/detection", "Run Detection"));
        } else {
            sb.append("<table><thead><tr><th>Code</th><th>Timestamp</th><th>Category</th><th>Source IP</th><th>Risk</th><th>Severity</th><th>Status</th></tr></thead><tbody>");
            int limit = Math.min(12, recentAlerts.size());
            for (int i = 0; i < limit; i++) {
                Alert a = recentAlerts.get(i);
                sb.append("<tr><td class='mono'>").append(a.getFormattedAlertCode()).append("</td>")
                  .append("<td>").append(a.getDetectionTimestamp().format(TIME_FMT)).append("</td>")
                  .append("<td><b>").append(ValidationUtil.escapeHtml(a.getThreatCategory())).append("</b></td>")
                  .append("<td class='mono'>").append(ValidationUtil.escapeHtml(a.getSourceIp())).append("</td>")
                  .append("<td><span class='risk-pill'>").append(a.getRiskScore()).append("/100</span></td>")
                  .append("<td>").append(LayoutView.severityBadge(a.getSeverity().name())).append("</td>")
                  .append("<td>").append(LayoutView.statusBadge(a.getStatus().name())).append("</td></tr>");
            }
            sb.append("</tbody></table>");
        }
        sb.append("</div>");
        return sb.toString();
    }

    private static String cell(String label, String val, String foot, String cls) {
        return "<div class='metric-cell'><div class='metric-kicker'>" + ValidationUtil.escapeHtml(label)
            + "</div><div class='metric-num " + cls + "'>" + ValidationUtil.escapeHtml(val)
            + "</div><div class='metric-foot'>" + ValidationUtil.escapeHtml(foot) + "</div></div>";
    }

    private static String barCard(String title, String sub, Map<String, Long> map, boolean sevColors) {
        StringBuilder sb = new StringBuilder("<div class='surface-card'><div class='card-head'><div><h3>")
            .append(ValidationUtil.escapeHtml(title)).append("</h3><p class='card-sub'>")
            .append(ValidationUtil.escapeHtml(sub)).append("</p></div></div>");

        long total = map.values().stream().mapToLong(Long::longValue).sum();
        if (map.isEmpty() || total == 0) {
            sb.append(LayoutView.emptyState("No Alert Analytics", "Run detection to populate charts.", "/detection", "Scan Logs")).append("</div>");
            return sb.toString();
        }
        long max = map.values().stream().mapToLong(Long::longValue).max().orElse(1L);
        String[] palette = {"#16CBEA", "#2563EB", "#14B8A6", "#F59E0B", "#EF4444", "#38BDF8"};
        int idx = 0;
        sb.append("<div class='bar-list'>");
        for (Map.Entry<String, Long> e : map.entrySet()) {
            String color = sevColors ? colorForSev(e.getKey()) : palette[idx % palette.length];
            idx++;
            sb.append(progressRow(e.getKey(), e.getValue(), max, color));
        }
        sb.append("</div></div>");
        return sb.toString();
    }

    private static String colorForSev(String s) {
        return switch (s) {
            case "CRITICAL" -> "#EF4444";
            case "HIGH" -> "#F97316";
            case "MEDIUM" -> "#F59E0B";
            default -> "#10B981";
        };
    }

    private static String progressRow(String label, long val, long max, String color) {
        long pct = max == 0 ? 0 : Math.max(val > 0 ? 5L : 0L, (val * 100L) / max);
        String tip = ValidationUtil.escapeHtml(label + ": " + val);
        return "<div data-tip='" + tip + "'><div class='bar-item-head'><span>" + ValidationUtil.escapeHtml(label)
            + "</span><span>" + val + "</span></div><div class='bar-track'><div class='bar-fill' style='width:" + pct + "%;background:" + color + "'></div></div></div>";
    }
}
