package com.cyberguard.view;

import com.cyberguard.model.LogRecord;
import com.cyberguard.model.SocSettings;
import com.cyberguard.util.ValidationUtil;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;

/**
 * Live Network Monitoring (/monitoring) - Horizontal control header + 3-stat ribbon + full-width flow table.
 */
public final class MonitoringView {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("dd MMM HH:mm:ss");

    private MonitoringView() {
    }

    public static String render(List<LogRecord> recentLogs, Set<String> blacklist, SocSettings settings) {
        long flaggedCount = recentLogs.stream().filter(r -> !"ALLOW".equals(r.getTrafficStatus())).count();
        long simCount = recentLogs.stream().filter(LogRecord::isSimulated).count();
        long realCount = recentLogs.size() - simCount;

        StringBuilder sb = new StringBuilder();
        sb.append("<section class='page-header'><div>")
          .append("<h2>Live Network Monitoring</h2>")
          .append("<p>Controlled telemetry monitor displaying source &amp; destination hosts, ports, protocols, and suspicious flags. ")
          .append(settings.isLiveStreamEnabled() ? "<span class='b LOW'>AUTO-STREAM ACTIVE</span>" : "<span class='b CONTAINED'>STANDBY</span>")
          .append("</p></div><div class='header-actions'>")
          .append("<form method='post' action='/monitoring/stream' style='margin:0'><button type='submit' style='margin-top:0'>Stream ").append(settings.getLiveStreamBatchSize()).append(" Simulated Events</button></form>")
          .append("<form method='post' action='/monitoring/toggle' style='margin:0'><button type='submit' class='ghost' style='margin-top:0'>")
          .append(settings.isLiveStreamEnabled() ? "Pause Auto-Stream" : "Enable Auto-Stream").append("</button></form>")
          .append("<form method='post' action='/analyze' style='margin:0'><button type='submit' class='sage' style='margin-top:0'>Scan Stream</button></form>")
          .append("</div></section>");

        if (settings.isLiveStreamEnabled()) {
            sb.append("<meta http-equiv='refresh' content='10'>")
              .append("<div class='msg'>Controlled live stream is active (refreshing every 10 seconds via Java backend).</div>");
        }

        sb.append("<section class='split-3'>")
          .append("<div class='mini-stat'><div class='label'>Stream Window</div><div class='val'>").append(recentLogs.size()).append("</div><div class='sub'>").append(realCount).append(" real / ").append(simCount).append(" simulated</div></div>")
          .append("<div class='mini-stat'><div class='label'>Flagged / Blocked Flows</div><div class='val' style='color:var(--crit)'>").append(flaggedCount).append("</div><div class='sub'>Failed logins, sensitive ports, or blacklist</div></div>")
          .append("<div class='mini-stat'><div class='label'>Blacklist Watchlist</div><div class='val'>").append(blacklist.size()).append("</div><div class='sub'>Monitored IPv4 threat indicators</div></div>")
          .append("</section>");

        sb.append("<div class='surface-card'><div class='card-head'><div><h3>Incoming Network Flows</h3>")
          .append("<p class='card-sub'>Most recent 35 records processed and persisted by LogService</p></div>")
          .append("<div class='action-row' style='margin:0'><a class='btn sm ghost' href='/add'>Manual Entry</a><a class='btn sm ghost' href='/logs'>Full Logs</a></div></div>");

        if (recentLogs.isEmpty()) {
            sb.append(LayoutView.emptyState("No Network Traffic Recorded",
                "Stream simulated events above or add real logs to monitor incoming activity.",
                "/add", "Add Network Log")).append("</div>");
            return sb.toString();
        }

        sb.append("<table><thead><tr><th>Timestamp</th><th>Source &rarr; Destination</th><th>Port / Proto</th><th>Activity</th><th>Volume</th><th>Status</th><th>Indicator</th><th>Origin</th></tr></thead><tbody>");
        for (LogRecord r : recentLogs) {
            boolean bl = blacklist.contains(r.getSourceIp());
            String indicator = bl ? "<span class='b CRITICAL'>BLACKLISTED</span>"
                : !"ALLOW".equals(r.getTrafficStatus()) ? "<span class='b HIGH'>SUSPICIOUS</span>"
                : "<span class='b LOW'>NORMAL</span>";
            sb.append("<tr><td>").append(r.getTimestamp().format(TIME_FMT)).append("</td>")
              .append("<td class='mono'><a href='/investigations?ip=").append(ValidationUtil.escapeHtml(r.getSourceIp())).append("'><b>").append(ValidationUtil.escapeHtml(r.getSourceIp())).append("</b></a> &rarr; ")
              .append(ValidationUtil.escapeHtml(r.getDestinationIp())).append("</td>")
              .append("<td class='mono'>").append(r.getDestinationPort()).append(" / ").append(ValidationUtil.escapeHtml(r.getProtocol())).append("</td>")
              .append("<td><code>").append(ValidationUtil.escapeHtml(r.getActivityType())).append("</code></td>")
              .append("<td>").append(ValidationUtil.formatBytes(r.getBytesTransferred())).append("</td>")
              .append("<td>").append(LayoutView.statusBadge(bl ? "BLOCKED" : r.getTrafficStatus())).append("</td>")
              .append("<td>").append(indicator).append("</td>")
              .append("<td>").append(LayoutView.statusBadge(r.getDataOrigin())).append("</td></tr>");
        }
        sb.append("</tbody></table></div>");
        return sb.toString();
    }
}
