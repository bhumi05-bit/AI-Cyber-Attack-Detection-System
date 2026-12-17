package com.cyberguard.view;

import com.cyberguard.model.LogRecord;
import com.cyberguard.util.ValidationUtil;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;

/**
 * Network Activity Logs (/logs) and Ingestion Workspace (/add) in Light Enterprise styling.
 */
public final class LogView {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm:ss");
    private static final int PAGE_SIZE = 15;

    private LogView() {
    }

    public static String renderAddPage(Set<String> blacklist) {
        StringBuilder chips = new StringBuilder();
        for (String ip : blacklist) {
            chips.append("<span class='chip'>").append(ValidationUtil.escapeHtml(ip)).append("</span>");
        }
        if (blacklist.isEmpty()) {
            chips.append("<span style='color:var(--muted);font-size:13px'>No blacklisted IPs configured.</span>");
        }

        return "<section class='page-header'><div><h2>Ingest Network Logs</h2>"
            + "<p>Record real manual telemetry events or batch-import CSV files.</p></div>"
            + "<div class='header-actions'><a class='btn ghost' style='margin-top:0' href='/logs'>&larr; Back to Activity Logs</a></div></section>"

            + "<div class='split-50-50'>"
            + "<form class='surface-card' method='post' action='/add' onsubmit='return validateManualLog(this)'>"
            + "<div class='card-head'><div><h3>Manual Network Event</h3>"
            + "<p class='card-sub'>Persisted with origin tag <code>REAL</code>.</p></div><span class='b REAL'>REAL</span></div>"
            + "<div class='split-50-50' style='margin-bottom:0;gap:14px'>"
            + "<div><label for='ipInput'>Source IPv4</label><input id='ipInput' name='ip' placeholder='e.g. 203.0.113.45' required></div>"
            + "<div><label for='dstIpInput'>Destination IPv4</label><input id='dstIpInput' name='dstIp' value='10.0.1.10' required></div></div>"
            + "<div class='split-50-50' style='margin-bottom:0;gap:14px'>"
            + "<div><label for='portInput'>Destination Port</label><input id='portInput' name='port' type='number' min='1' max='65535' placeholder='22' required></div>"
            + "<div><label for='protoInput'>Protocol</label><select id='protoInput' name='protocol'>"
            + "<option value='TCP'>TCP</option><option value='UDP'>UDP</option>"
            + "<option value='ICMP'>ICMP</option><option value='HTTP'>HTTP</option><option value='HTTPS'>HTTPS</option>"
            + "</select></div></div>"
            + "<div class='split-50-50' style='margin-bottom:0;gap:14px'>"
            + "<div><label for='actInput'>Activity Type</label><select id='actInput' name='action'>"
            + "<option value='CONNECT'>CONNECT</option><option value='LOGIN_FAILED'>LOGIN_FAILED</option>"
            + "<option value='LOGIN_SUCCESS'>LOGIN_SUCCESS</option><option value='DATA_TRANSFER'>DATA_TRANSFER</option>"
            + "</select></div>"
            + "<div><label for='bytesInput'>Bytes Transferred</label><input id='bytesInput' name='bytes' type='number' min='0' value='0' required></div></div>"
            + "<button type='submit'>Save Network Log</button>"
            + "</form>"

            + "<div style='display:flex;flex-direction:column;gap:22px'>"
            + "<form class='surface-card' style='margin-bottom:0' method='post' action='/upload'>"
            + "<div class='card-head'><div><h3>Import CSV Telemetry</h3>"
            + "<p class='card-sub'>Expected columns: <code>ip,port,protocol,action,bytes</code></p></div></div>"
            + "<label for='csvFileInput'>Select .csv or .txt File</label>"
            + "<input id='csvFileInput' type='file' accept='.csv,.txt' onchange='loadCsvFile(this)'>"
            + "<label for='csvTextarea'>CSV Preview / Paste Rows</label>"
            + "<textarea id='csvTextarea' name='csv' rows='5' placeholder='203.0.113.45,22,TCP,LOGIN_FAILED,0&#10;10.0.0.15,443,HTTPS,DATA_TRANSFER,75000000'></textarea>"
            + "<button type='submit' class='sage'>Import CSV Records</button>"
            + "</form>"

            + "<div class='surface-card' style='margin-bottom:0'><div class='card-head'><div><h3>Quick Blacklist Watchlist</h3>"
            + "<p class='card-sub'>Traffic from listed IPs triggers CRITICAL alerts.</p></div>"
            + "<a class='btn sm ghost' href='/blacklist'>Manage</a></div>"
            + "<div style='margin-bottom:12px'>" + chips + "</div>"
            + "<form method='post' action='/blacklist' style='display:flex;gap:10px;align-items:end'>"
            + "<div style='flex:1'><label for='quickBlIp' style='margin-top:0'>Add IPv4</label>"
            + "<input id='quickBlIp' name='ip' placeholder='185.220.101.7' required></div>"
            + "<input type='hidden' name='returnTo' value='/add'>"
            + "<button type='submit' class='danger' style='margin-top:0'>Blacklist</button>"
            + "</form></div></div></div>";
    }

    public static String renderLogsPage(
            List<LogRecord> logs,
            Set<String> blacklist,
            String ipQuery,
            String protocolFilter,
            String activityFilter,
            String originFilter,
            String sortBy,
            int requestedPage) {

        int total = logs.size();
        int totalPages = Math.max(1, (int) Math.ceil((double) total / PAGE_SIZE));
        int currentPage = Math.max(1, Math.min(requestedPage, totalPages));
        int fromIdx = (currentPage - 1) * PAGE_SIZE;
        int toIdx = Math.min(fromIdx + PAGE_SIZE, total);
        List<LogRecord> pageItems = total == 0 ? List.of() : logs.subList(fromIdx, toIdx);

        StringBuilder sb = new StringBuilder();
        sb.append("<section class='page-header'><div><h2>Network Activity Logs</h2>")
          .append("<p>Search, filter, sort, and export persisted real and simulated telemetry records.</p></div>")
          .append("<div class='header-actions'>")
          .append("<a class='btn' style='margin-top:0' href='/add'>+ Add / Import Logs</a>")
          .append("<form method='post' action='/analyze' style='margin:0'><button type='submit' class='sage' style='margin-top:0'>Run Threat Scan</button></form>")
          .append("<a class='btn ghost' style='margin-top:0' href='/logs/export'>Export CSV</a>")
          .append("<form method='post' action='/clear' style='margin:0' onsubmit=\"return confirm('Delete all persisted network logs?')\">")
          .append("<button type='submit' class='danger' style='margin-top:0'>Clear Logs</button></form>")
          .append("</div></section>");

        sb.append("<div class='surface-card'><form method='get' action='/logs' class='filter-bar'>")
          .append("<div><label>Search Source / Dest IP</label><input name='ip' value='")
          .append(ValidationUtil.escapeHtml(ipQuery == null ? "" : ipQuery))
          .append("' placeholder='e.g. 203.0.113'></div>")
          .append("<div><label>Protocol</label><select name='protocol'>")
          .append(option("ALL", "All Protocols", protocolFilter))
          .append(option("TCP", "TCP", protocolFilter))
          .append(option("UDP", "UDP", protocolFilter))
          .append(option("ICMP", "ICMP", protocolFilter))
          .append(option("HTTP", "HTTP", protocolFilter))
          .append(option("HTTPS", "HTTPS", protocolFilter))
          .append("</select></div>")
          .append("<div><label>Activity</label><select name='activity'>")
          .append(option("ALL", "All Activities", activityFilter))
          .append(option("CONNECT", "CONNECT", activityFilter))
          .append(option("LOGIN_FAILED", "LOGIN_FAILED", activityFilter))
          .append(option("LOGIN_SUCCESS", "LOGIN_SUCCESS", activityFilter))
          .append(option("DATA_TRANSFER", "DATA_TRANSFER", activityFilter))
          .append("</select></div>")
          .append("<div><label>Origin</label><select name='origin'>")
          .append(option("ALL", "Real + Simulated", originFilter))
          .append(option("REAL", "Real Only", originFilter))
          .append(option("SIMULATED", "Simulated Only", originFilter))
          .append("</select></div>")
          .append("<div><label>Sort</label><select name='sort'>")
          .append(option("newest", "Newest First", sortBy))
          .append(option("oldest", "Oldest First", sortBy))
          .append(option("ip", "Source IP (A-Z)", sortBy))
          .append(option("port", "Port (Low-High)", sortBy))
          .append(option("bytes", "Bytes (High-Low)", sortBy))
          .append("</select></div>")
          .append("<div class='filter-actions'><button type='submit'>Filter</button>")
          .append("<a class='btn ghost' href='/logs'>Reset</a></div>")
          .append("</form>");

        if (pageItems.isEmpty()) {
            sb.append(LayoutView.emptyState(
                "No Network Logs Found",
                "No records match your current filters, or no logs have been ingested yet.",
                "/add",
                "Add Network Logs"
            )).append("</div>");
            return sb.toString();
        }

        sb.append("<table><thead><tr><th>ID</th><th>Timestamp</th><th>Source IP</th><th>Dest IP</th><th>Port / Proto</th><th>Activity</th><th>Volume</th><th>Status</th><th>Origin</th></tr></thead><tbody>");
        for (LogRecord r : pageItems) {
            boolean blacklisted = blacklist.contains(r.getSourceIp());
            sb.append("<tr><td class='mono'>#").append(r.getId()).append("</td>")
              .append("<td>").append(r.getTimestamp().format(TIME_FMT)).append("</td>")
              .append("<td class='mono'><a href='/investigations?ip=").append(ValidationUtil.escapeHtml(r.getSourceIp())).append("'><b>").append(ValidationUtil.escapeHtml(r.getSourceIp())).append("</b></a></td>")
              .append("<td class='mono'>").append(ValidationUtil.escapeHtml(r.getDestinationIp())).append("</td>")
              .append("<td class='mono'>").append(r.getDestinationPort()).append(" / ").append(ValidationUtil.escapeHtml(r.getProtocol())).append("</td>")
              .append("<td><code>").append(ValidationUtil.escapeHtml(r.getActivityType())).append("</code></td>")
              .append("<td>").append(ValidationUtil.formatBytes(r.getBytesTransferred())).append("</td>")
              .append("<td>").append(LayoutView.statusBadge(blacklisted ? "BLOCKED" : r.getTrafficStatus())).append("</td>")
              .append("<td>").append(LayoutView.statusBadge(r.getDataOrigin())).append("</td></tr>");
        }
        sb.append("</tbody></table>");

        sb.append("<div class='pagination'><span>Showing <b>").append(fromIdx + 1).append("-").append(toIdx)
          .append("</b> of <b>").append(total).append("</b> &middot; Page <b>")
          .append(currentPage).append("</b> of <b>").append(totalPages).append("</b></span>")
          .append("<div class='page-btns'>");

        if (currentPage > 1) {
            sb.append("<a class='page-num' href='").append(pageUrl(ipQuery, protocolFilter, activityFilter, originFilter, sortBy, currentPage - 1)).append("'>&laquo;</a>");
        }
        int startPage = Math.max(1, currentPage - 2);
        int endPage = Math.min(totalPages, currentPage + 2);
        for (int p = startPage; p <= endPage; p++) {
            sb.append("<a class='page-num ").append(p == currentPage ? "active" : "").append("' href='")
              .append(pageUrl(ipQuery, protocolFilter, activityFilter, originFilter, sortBy, p)).append("'>").append(p).append("</a>");
        }
        if (currentPage < totalPages) {
            sb.append("<a class='page-num' href='").append(pageUrl(ipQuery, protocolFilter, activityFilter, originFilter, sortBy, currentPage + 1)).append("'>&raquo;</a>");
        }
        sb.append("</div></div></div>");
        return sb.toString();
    }

    private static String pageUrl(String ip, String proto, String activity, String origin, String sort, int page) {
        return "/logs?ip=" + enc(ip) + "&protocol=" + enc(proto) + "&activity=" + enc(activity)
            + "&origin=" + enc(origin) + "&sort=" + enc(sort) + "&page=" + page;
    }

    private static String enc(String val) {
        return URLEncoder.encode(val == null ? "" : val, StandardCharsets.UTF_8);
    }

    private static String option(String value, String label, String selected) {
        boolean match = value.equalsIgnoreCase(selected == null ? "" : selected);
        return "<option value='" + value + "'" + (match ? " selected" : "") + ">" + label + "</option>";
    }
}
