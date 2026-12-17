package com.cyberguard.view;

import com.cyberguard.model.Alert;
import com.cyberguard.model.AlertStatus;
import com.cyberguard.util.ValidationUtil;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Advanced Alert Management (/alerts) and Attack History (/history) with severity, status, and date filters.
 */
public final class AlertView {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm:ss");

    private AlertView() {
    }

    public static String render(
            boolean isHistoryMode,
            List<Alert> alerts,
            List<String> categories,
            String statusFilter,
            String severityFilter,
            String categoryFilter,
            String searchQuery,
            String fromDate,
            String toDate) {

        String actionTarget = isHistoryMode ? "/history" : "/alerts";
        StringBuilder sb = new StringBuilder();

        sb.append("<section class='page-header'><div><h2>")
          .append(isHistoryMode ? "Attack History &amp; Alert Audit" : "Advanced Alert Management")
          .append("</h2><p>")
          .append(isHistoryMode
              ? "Complete historical record of detected alerts, investigation notes, and resolutions."
              : "Triage alerts by severity (Critical, High, Medium, Low), status (Open, Investigating, Resolved), and date.")
          .append("</p></div><div class='header-actions'>");

        if (!isHistoryMode) {
            sb.append("<form method='post' action='/analyze' style='margin:0'><button type='submit' style='margin-top:0'>Run Threat Detection</button></form>")
              .append("<form method='post' action='/alerts/resolve-all' style='margin:0' onsubmit=\"return confirm('Resolve all open alerts?')\">")
              .append("<button type='submit' class='ok' style='margin-top:0'>Resolve All Open</button></form>")
              .append("<a class='btn ghost' style='margin-top:0' href='/investigations'>IP Investigation</a>");
        } else {
            sb.append("<a class='btn ghost' style='margin-top:0' href='/alerts'>&larr; Active Security Alerts</a>")
              .append("<a class='btn sage' style='margin-top:0' href='/investigations'>IP Investigation</a>");
        }
        sb.append("</div></section>");

        sb.append("<div class='surface-card'><form method='get' action='").append(actionTarget).append("' class='filter-bar'>")
          .append("<div><label>Search IP / Alert / Notes</label><input name='q' value='")
          .append(ValidationUtil.escapeHtml(searchQuery == null ? "" : searchQuery))
          .append("' placeholder='e.g. 203.0.113.45 or Brute Force'></div>")
          .append("<div><label>Severity</label><select name='severity'>")
          .append(opt("ALL", "All Severities", severityFilter))
          .append(opt("CRITICAL", "CRITICAL", severityFilter))
          .append(opt("HIGH", "HIGH", severityFilter))
          .append(opt("MEDIUM", "MEDIUM", severityFilter))
          .append(opt("LOW", "LOW", severityFilter))
          .append("</select></div>")
          .append("<div><label>Status</label><select name='status'>")
          .append(opt("OPEN", "Open (New + Investigating)", statusFilter))
          .append(opt("NEW", "NEW (Open)", statusFilter))
          .append(opt("INVESTIGATING", "INVESTIGATING", statusFilter))
          .append(opt("CONTAINED", "CONTAINED", statusFilter))
          .append(opt("RESOLVED", "RESOLVED", statusFilter))
          .append(opt("ALL", "All Statuses", statusFilter))
          .append("</select></div>")
          .append("<div><label>Category</label><select name='category'>")
          .append(opt("ALL", "All Categories", categoryFilter));

        for (String cat : categories) {
            sb.append(opt(cat, cat, categoryFilter));
        }
        sb.append("</select></div>")
          .append("<div><label>From Date</label><input type='date' name='from' value='")
          .append(ValidationUtil.escapeHtml(fromDate == null ? "" : fromDate)).append("'></div>")
          .append("<div><label>To Date</label><input type='date' name='to' value='")
          .append(ValidationUtil.escapeHtml(toDate == null ? "" : toDate)).append("'></div>")
          .append("<div class='filter-actions'><button type='submit'>Filter</button>")
          .append("<a class='btn ghost' href='").append(actionTarget).append("'>Reset</a></div>")
          .append("</form>");

        if (alerts.isEmpty()) {
            sb.append(LayoutView.emptyState(
                isHistoryMode ? "No Attack History Found" : "No Matching Security Alerts",
                "Adjust your severity/date filters or run threat detection.",
                "/detection", "Open Detection Engine"
            )).append("</div>");
            return sb.toString();
        }

        sb.append("<table><thead><tr><th>Alert ID</th><th>Detected At</th><th>Source IP</th><th>Category</th><th>Risk</th><th>Severity</th><th>Details &amp; Notes</th><th>Status</th><th>Actions</th></tr></thead><tbody>");
        for (Alert a : alerts) {
            String statusLabel = a.getStatus() == AlertStatus.NEW ? "OPEN" : a.getStatus().name();
            sb.append("<tr><td class='mono'><b>").append(a.getFormattedAlertCode()).append("</b></td>")
              .append("<td style='white-space:nowrap'>").append(a.getDetectionTimestamp().format(TIME_FMT)).append("</td>")
              .append("<td class='mono'><a href='/investigations?ip=").append(ValidationUtil.escapeHtml(a.getSourceIp())).append("'>")
              .append(ValidationUtil.escapeHtml(a.getSourceIp())).append("</a></td>")
              .append("<td><b>").append(ValidationUtil.escapeHtml(a.getThreatCategory())).append("</b></td>")
              .append("<td><span class='risk-pill'>").append(a.getRiskScore()).append("/100</span></td>")
              .append("<td>").append(LayoutView.severityBadge(a.getSeverity().name())).append("</td>")
              .append("<td style='max-width:300px'><div>").append(ValidationUtil.escapeHtml(a.getDescription())).append("</div>");
            if (!ValidationUtil.isBlank(a.getInvestigationNotes())) {
                sb.append("<div class='card-sub' style='color:var(--cyan);margin-top:4px'>Note: ")
                  .append(ValidationUtil.escapeHtml(a.getInvestigationNotes())).append("</div>");
            }
            sb.append("</td><td>").append(LayoutView.statusBadge(statusLabel)).append("</td>")
              .append("<td style='white-space:nowrap'><div style='display:flex;gap:6px;align-items:center'>")
              .append("<a class='btn sm ghost' href='/investigations?id=").append(a.getId()).append("'>Details / Notes</a>");

            if (a.getStatus().isOpen()) {
                sb.append("<form method='post' action='/resolve' style='margin:0'><input type='hidden' name='id' value='")
                  .append(a.getId()).append("'><button type='submit' class='sm ok'>Resolve</button></form>");
            } else if (a.getResolvedTimestamp() != null) {
                sb.append("<span style='font-size:11.5px;color:var(--muted)'>by ")
                  .append(ValidationUtil.escapeHtml(a.getResolvedBy() == null ? "admin" : a.getResolvedBy())).append("</span>");
            }
            sb.append("</div></td></tr>");
        }
        sb.append("</tbody></table></div>");
        return sb.toString();
    }

    private static String opt(String val, String label, String selected) {
        boolean match = val.equalsIgnoreCase(selected == null ? "" : selected);
        return "<option value='" + ValidationUtil.escapeHtml(val) + "'" + (match ? " selected" : "") + ">"
            + ValidationUtil.escapeHtml(label) + "</option>";
    }
}
