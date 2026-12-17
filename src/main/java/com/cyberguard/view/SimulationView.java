package com.cyberguard.view;

import com.cyberguard.model.Alert;
import com.cyberguard.model.LogRecord;
import com.cyberguard.model.SimulationResult;
import com.cyberguard.util.ValidationUtil;

import java.time.format.DateTimeFormatter;

/**
 * Attack Simulation Lab (/simulation) - 2x2 Scenario Cards + Real Engine Output Report.
 */
public final class SimulationView {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm:ss");

    private SimulationView() {
    }

    public static String render(SimulationResult lastResult) {
        String[][] scenarios = {
            {"suspicious-login", "Suspicious Login Activity", "Generates 7 failed SSH login attempts from 203.0.113.105 targeting port 22.", "Brute Force Login"},
            {"traffic-spike", "Unusual Traffic Spike", "Simulates outbound HTTPS payloads (84 MB & 72 MB) from 10.0.4.77 indicating potential exfiltration.", "Large Data Transfer"},
            {"connection-burst", "Repeated Connection Attempts", "Simulates 20 rapid TCP/HTTP connections across 8 destination ports from 192.0.2.144.", "Flood + Port Scan"},
            {"suspicious-ip", "Suspicious IP Activity", "Simulates traffic from a blacklisted host targeting sensitive RDP (3389) and SMB (445) ports.", "Blacklist + Sensitive Port"}
        };

        StringBuilder sb = new StringBuilder();
        sb.append("<section class='page-header'><div><h2>Attack Simulation Lab</h2>")
          .append("<p>Safe demonstration module that generates <code>SIMULATED</code> logs and feeds them directly into the Java <code>DetectionEngine</code>.</p></div>")
          .append("<div class='header-actions'>")
          .append("<form method='post' action='/simulation/clear-sim' style='margin:0' onsubmit=\"return confirm('Remove all SIMULATED logs while keeping REAL logs?')\">")
          .append("<button type='submit' class='danger' style='margin-top:0'>Clear Simulated Telemetry</button></form>")
          .append("</div></section>");

        sb.append("<section class='split-50-50'>");
        for (String[] sc : scenarios) {
            sb.append("<div class='surface-card'><div class='card-head'><div><h3>").append(sc[1]).append("</h3>")
              .append("<p class='card-sub'>Expected Trigger: <code>").append(sc[3]).append("</code></p></div>")
              .append("<span class='b SIMULATED'>SCENARIO</span></div>")
              .append("<p class='card-sub' style='margin-bottom:16px'>").append(sc[2]).append("</p>")
              .append("<form method='post' action='/simulation/run' style='margin:0'>")
              .append("<input type='hidden' name='scenario' value='").append(sc[0]).append("'>")
              .append("<button type='submit' style='margin-top:0'>Execute Scenario</button></form></div>");
        }
        sb.append("</section>");

        if (lastResult == null) {
            sb.append("<div class='surface-card'>").append(LayoutView.emptyState(
                "No Simulation Executed Yet",
                "Select any scenario card above to generate sample telemetry and view real DetectionEngine output.",
                null, null
            )).append("</div>");
            return sb.toString();
        }

        sb.append("<div class='surface-card'><div class='card-head'><div><h3>Simulation Execution Report: ")
          .append(ValidationUtil.escapeHtml(lastResult.scenarioTitle())).append("</h3>")
          .append("<p class='card-sub'>Executed ").append(lastResult.executedAt().format(TIME_FMT))
          .append(" &middot; Events generated: <b>").append(lastResult.eventsGenerated())
          .append("</b> &middot; New alerts saved: <b>").append(lastResult.newAlertsCreated()).append("</b></p></div>")
          .append("<a class='btn sm ghost' href='/alerts'>Open Security Alerts</a></div>");

        sb.append("<h4 style='margin:8px 0 10px'>Detection Engine Findings (").append(lastResult.engineFindings().size()).append(")</h4>")
          .append("<table><thead><tr><th>Category</th><th>Source IP</th><th>Risk Score</th><th>Severity</th><th>Detection Reason</th></tr></thead><tbody>");
        for (Alert a : lastResult.engineFindings()) {
            sb.append("<tr><td><b>").append(ValidationUtil.escapeHtml(a.getThreatCategory())).append("</b></td>")
              .append("<td class='mono'>").append(ValidationUtil.escapeHtml(a.getSourceIp())).append("</td>")
              .append("<td><span class='risk-pill'>").append(a.getRiskScore()).append("/100</span></td>")
              .append("<td>").append(LayoutView.severityBadge(a.getSeverity().name())).append("</td>")
              .append("<td>").append(ValidationUtil.escapeHtml(a.getDescription())).append("</td></tr>");
        }
        sb.append("</tbody></table>");

        sb.append("<h4 style='margin:22px 0 10px'>Generated Telemetry Sample (").append(lastResult.generatedLogs().size()).append(" events)</h4>")
          .append("<table><thead><tr><th>ID</th><th>Source IP</th><th>Dest IP:Port</th><th>Protocol</th><th>Activity</th><th>Volume</th><th>Origin</th></tr></thead><tbody>");
        int maxRows = Math.min(10, lastResult.generatedLogs().size());
        for (int i = 0; i < maxRows; i++) {
            LogRecord r = lastResult.generatedLogs().get(i);
            sb.append("<tr><td class='mono'>#").append(r.getId()).append("</td>")
              .append("<td class='mono'>").append(ValidationUtil.escapeHtml(r.getSourceIp())).append("</td>")
              .append("<td class='mono'>").append(ValidationUtil.escapeHtml(r.getDestinationIp())).append(":").append(r.getDestinationPort()).append("</td>")
              .append("<td>").append(ValidationUtil.escapeHtml(r.getProtocol())).append("</td>")
              .append("<td><code>").append(ValidationUtil.escapeHtml(r.getActivityType())).append("</code></td>")
              .append("<td>").append(ValidationUtil.formatBytes(r.getBytesTransferred())).append("</td>")
              .append("<td>").append(LayoutView.statusBadge(r.getDataOrigin())).append("</td></tr>");
        }
        sb.append("</tbody></table></div>");
        return sb.toString();
    }
}
