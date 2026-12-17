package com.cyberguard.view;

import com.cyberguard.model.Alert;
import com.cyberguard.model.SocSettings;
import com.cyberguard.service.DetectionEngine;
import com.cyberguard.util.ValidationUtil;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Threat Detection Engine (/detection) - Split layout: Left Ruleset Specification, Right Scored Detection Output.
 */
public final class ThreatDetectionView {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm:ss");

    private ThreatDetectionView() {
    }

    public static String render(
            long totalLogs,
            long activeAlerts,
            int blacklistedCount,
            int totalScans,
            LocalDateTime lastScan,
            String engineName,
            SocSettings settings,
            List<Alert> latestDetections) {

        String lastScanStr = lastScan == null ? "Not executed yet" : lastScan.format(TIME_FMT);

        StringBuilder sb = new StringBuilder();
        sb.append("<section class='page-header'><div>")
          .append("<h2>").append(ValidationUtil.escapeHtml(engineName)).append("</h2>")
          .append("<p>Explainable heuristic rule engine (modular <code>ThreatDetector</code>) &bull; ")
          .append(totalLogs).append(" log(s) ready &bull; Last scan: <b>").append(ValidationUtil.escapeHtml(lastScanStr))
          .append("</b> (").append(totalScans).append(" scan(s) run)</p></div>")
          .append("<div class='header-actions'>")
          .append("<form method='post' action='/analyze' style='margin:0'><button type='submit' style='margin-top:0'>Run Detection Scan</button></form>")
          .append("<a class='btn ghost' style='margin-top:0' href='/settings'>Tune Thresholds</a>")
          .append("<a class='btn sage' style='margin-top:0' href='/alerts'>Open Alerts (").append(activeAlerts).append(")</a>")
          .append("</div></section>");

        sb.append("<section class='split-35-65'>");

        // Left Panel: Rule Specifications
        sb.append("<div class='surface-card'><div class='card-head'><div><h3>Active Heuristic Rules</h3>")
          .append("<p class='card-sub'>Thresholds loaded from <code>SocSettings</code> &bull; Blacklist: ").append(blacklistedCount).append(" IPs</p></div><span class='b LOW'>ACTIVE</span></div>")
          .append("<ul class='rule-list'>")
          .append(ruleItem("Blacklisted IP Match", "Flags traffic matching the persistent TreeSet blacklist (Risk 90-100).", "CRITICAL"))
          .append(ruleItem("Brute Force Login", ">= " + settings.getBruteForceLimit() + " LOGIN_FAILED events from one IP (Risk 65-98).", "HIGH"))
          .append(ruleItem("Port Scan Pattern", ">= " + settings.getPortScanLimit() + " distinct ports probed per IP (Risk 68-92).", "HIGH"))
          .append(ruleItem("Request Flood (DoS)", ">= " + settings.getFloodLimit() + " requests from one IP (Risk 70-95).", "HIGH"))
          .append(ruleItem("Large Data Transfer", ">= " + settings.getLargeTransferMb() + " MB single flow or 3x cumulative (Risk 62-84).", "MEDIUM"))
          .append(ruleItem("Sensitive Port Access", "Targets ports " + DetectionEngine.SENSITIVE_PORTS + " (Risk 52-78).", "MEDIUM"))
          .append("</ul></div>");

        // Right Panel: Scored Detections
        sb.append("<div class='surface-card'><div class='card-head'><div><h3>Latest Scored Detections</h3>")
          .append("<p class='card-sub'>Each threat includes a 0-100 risk score, detection reason, and recommended action</p></div></div>");

        if (latestDetections.isEmpty()) {
            sb.append(LayoutView.emptyState("No Threats Detected Yet",
                "Run a detection scan or launch a Simulation Lab scenario to review scored detections.",
                "/simulation", "Open Simulation Lab"));
        } else {
            sb.append("<table><thead><tr><th>Time</th><th>Category &amp; IP</th><th>Risk Score</th><th>Severity</th><th>Reason &amp; Recommended Action</th></tr></thead><tbody>");
            for (Alert a : latestDetections) {
                sb.append("<tr><td style='white-space:nowrap'>").append(a.getDetectionTimestamp().format(TIME_FMT)).append("</td>")
                  .append("<td><b>").append(ValidationUtil.escapeHtml(a.getThreatCategory())).append("</b><br><span class='mono' style='color:var(--muted)'>")
                  .append(ValidationUtil.escapeHtml(a.getSourceIp())).append("</span></td>")
                  .append("<td><span class='risk-pill'>").append(a.getRiskScore()).append("/100</span></td>")
                  .append("<td>").append(LayoutView.severityBadge(a.getSeverity().name())).append("</td>")
                  .append("<td><div>").append(ValidationUtil.escapeHtml(a.getDescription())).append("</div>")
                  .append("<div class='card-sub' style='color:var(--cyan);margin-top:4px'>Recommended: ")
                  .append(ValidationUtil.escapeHtml(a.getRecommendedAction())).append("</div></td></tr>");
            }
            sb.append("</tbody></table>");
        }
        sb.append("</div></section>");
        return sb.toString();
    }

    private static String ruleItem(String name, String desc, String severity) {
        return "<li><div><div style='font-weight:700;color:var(--text);margin-bottom:2px'>" + ValidationUtil.escapeHtml(name)
            + "</div><div class='card-sub' style='margin:0'>" + ValidationUtil.escapeHtml(desc) + "</div></div>"
            + LayoutView.severityBadge(severity) + "</li>";
    }
}
