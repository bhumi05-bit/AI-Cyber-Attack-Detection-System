package com.cyberguard.view;

import com.cyberguard.model.ThreatIntelRecord;
import com.cyberguard.util.ValidationUtil;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Threat Intelligence Centre (/threat-intel) - Split workspace: Directory table + Sticky indicator panel.
 */
public final class ThreatIntelView {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");

    private ThreatIntelView() {
    }

    public static String render(
            List<ThreatIntelRecord> records,
            Map<String, Long> alertCounts,
            Set<String> blacklist,
            String searchQuery,
            String riskFilter) {

        StringBuilder sb = new StringBuilder();
        sb.append("<section class='page-header'><div><h2>Threat Intelligence Centre</h2>")
          .append("<p>Local suspicious IP reputation database correlated with active alerts and blacklist records.</p></div>")
          .append("<div class='header-actions'><a class='btn ghost' style='margin-top:0' href='/blacklist'>Manage Blacklist</a></div></section>");

        sb.append("<div class='split-60-40'>");

        sb.append("<div class='surface-card'><form method='get' action='/threat-intel' class='filter-bar'>")
          .append("<div><label>Search IP / Category / Notes</label><input name='q' value='")
          .append(ValidationUtil.escapeHtml(searchQuery == null ? "" : searchQuery))
          .append("' placeholder='e.g. 185.220 or Scanner'></div>")
          .append("<div><label>Risk Level</label><select name='risk'>")
          .append(opt("ALL", "All Levels", riskFilter))
          .append(opt("CRITICAL", "CRITICAL", riskFilter))
          .append(opt("HIGH", "HIGH", riskFilter))
          .append(opt("MEDIUM", "MEDIUM", riskFilter))
          .append(opt("LOW", "LOW", riskFilter))
          .append("</select></div>")
          .append("<div class='filter-actions'><button type='submit'>Filter</button><a class='btn ghost' href='/threat-intel'>Reset</a></div></form>");

        if (records.isEmpty()) {
            sb.append(LayoutView.emptyState("No Threat Intelligence Records",
                "Add an IP reputation indicator on the right or adjust your filter.", null, null));
        } else {
            sb.append("<table><thead><tr><th>IP Address</th><th>Reputation</th><th>Category &amp; Notes</th><th>Risk</th><th>Alerts</th><th>Seen</th><th></th></tr></thead><tbody>");
            for (ThreatIntelRecord r : records) {
                long assocAlerts = alertCounts.getOrDefault(r.getIpAddress(), 0L);
                boolean bl = blacklist.contains(r.getIpAddress());
                sb.append("<tr><td class='mono'><a href='/investigations?ip=").append(ValidationUtil.escapeHtml(r.getIpAddress())).append("'><b>").append(ValidationUtil.escapeHtml(r.getIpAddress())).append("</b></a>")
                  .append(bl ? "<br><span class='b CRITICAL' style='margin-top:4px'>BLACKLISTED</span>" : "").append("</td>")
                  .append("<td>").append(LayoutView.statusBadge(r.getReputation())).append("</td>")
                  .append("<td><div><b>").append(ValidationUtil.escapeHtml(r.getThreatCategory())).append("</b></div>")
                  .append("<div class='card-sub'>").append(ValidationUtil.escapeHtml(r.getNotes())).append("</div></td>")
                  .append("<td>").append(LayoutView.severityBadge(r.getRiskLevel().name()))
                  .append(" <span class='risk-pill'>").append(r.getRiskScore()).append("</span></td>")
                  .append("<td><b>").append(assocAlerts).append("</b></td>")
                  .append("<td style='font-size:11.5px;color:var(--muted)'>First: ").append(r.getFirstSeen().format(TIME_FMT))
                  .append("<br>Last: ").append(r.getLastSeen().format(TIME_FMT)).append("</td>")
                  .append("<td><form method='post' action='/threat-intel/delete' style='margin:0'><input type='hidden' name='ip' value='")
                  .append(ValidationUtil.escapeHtml(r.getIpAddress())).append("'><button type='submit' class='sm danger'>Delete</button></form></td></tr>");
            }
            sb.append("</tbody></table>");
        }
        sb.append("</div>");

        sb.append("<form class='surface-card' method='post' action='/threat-intel/add'>"
          + "<div class='card-head'><div><h3>Add / Update Indicator</h3>"
          + "<p class='card-sub'>Store local IP reputation intelligence</p></div></div>"
          + "<label>IPv4 Address</label><input name='ip' placeholder='e.g. 198.51.100.44' required>"
          + "<label>Reputation</label><select name='reputation'>"
          + "<option value='MALICIOUS'>MALICIOUS</option><option value='SUSPICIOUS'>SUSPICIOUS</option>"
          + "<option value='MONITORED'>MONITORED</option><option value='CLEAN'>CLEAN</option></select>"
          + "<label>Threat Category</label><input name='category' placeholder='e.g. Credential Stuffing' required>"
          + "<div class='split-50-50' style='margin-bottom:0;gap:12px'>"
          + "<div><label>Risk Level</label><select name='riskLevel'>"
          + "<option value='CRITICAL'>CRITICAL</option><option value='HIGH' selected>HIGH</option>"
          + "<option value='MEDIUM'>MEDIUM</option><option value='LOW'>LOW</option></select></div>"
          + "<div><label>Risk Score (0-100)</label><input name='riskScore' type='number' min='0' max='100' value='80' required></div></div>"
          + "<label>Analyst Notes</label><textarea name='notes' rows='3' placeholder='Observed probing SSH port 22...'></textarea>"
          + "<button type='submit'>Save Threat Indicator</button>"
          + "</form></div>");

        return sb.toString();
    }

    private static String opt(String val, String label, String selected) {
        boolean match = val.equalsIgnoreCase(selected == null ? "" : selected);
        return "<option value='" + val + "'" + (match ? " selected" : "") + ">" + label + "</option>";
    }
}
