package com.cyberguard.view;

import com.cyberguard.model.Alert;
import com.cyberguard.model.AlertStatus;
import com.cyberguard.model.LogRecord;
import com.cyberguard.model.ThreatIntelRecord;
import com.cyberguard.service.AlertService.IpProfile;
import com.cyberguard.util.ValidationUtil;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Advanced Incident & IP Investigation Centre (/investigations).
 * Supports direct IP investigation (?ip=...) and alert triage (?id=...).
 */
public final class InvestigationView {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm:ss");

    private InvestigationView() {
    }

    public static String render(
            List<Alert> allAlerts,
            Alert selected,
            String targetIp,
            IpProfile ipProfile,
            boolean isBlacklisted,
            ThreatIntelRecord intelRecord,
            List<LogRecord> relatedLogs) {

        StringBuilder sb = new StringBuilder();
        sb.append("<section class='page-header'><div><h2>Incident &amp; IP Investigation</h2>")
          .append("<p>Look up any source IP address or open an alert to inspect logs, reputation, blacklist status, notes, and history.</p></div>")
          .append("<div class='header-actions'><form method='get' action='/investigations' style='display:flex;gap:8px;margin:0'>")
          .append("<input name='ip' value='").append(ValidationUtil.escapeHtml(targetIp))
          .append("' placeholder='Investigate IPv4 (e.g. 203.0.113.45)' style='width:240px'>")
          .append("<button type='submit' style='margin-top:0'>Investigate IP</button></form>")
          .append("<a class='btn ghost' style='margin-top:0' href='/alerts'>Alerts Console</a></div></section>");

        // Advanced IP Investigation Profile Card
        if (ipProfile != null && !ValidationUtil.isBlank(targetIp)) {
            sb.append("<div class='surface-card'><div class='card-head'><div><h3>IP Investigation Dossier: <code>")
              .append(ValidationUtil.escapeHtml(targetIp)).append("</code></h3>")
              .append("<p class='card-sub'>")
              .append(intelRecord != null
                  ? "Threat Intel: <b>" + ValidationUtil.escapeHtml(intelRecord.getReputation()) + "</b> (" + ValidationUtil.escapeHtml(intelRecord.getThreatCategory()) + ")"
                  : "No local Threat Intelligence entry recorded yet for this IP.")
              .append("</p></div><div style='display:flex;gap:10px;align-items:center'>")
              .append(isBlacklisted ? "<span class='b CRITICAL'>BLACKLISTED</span>" : "<span class='b LOW'>NOT BLACKLISTED</span>")
              .append("<form method='post' action='/investigations/blacklist' style='margin:0'>")
              .append("<input type='hidden' name='ip' value='").append(ValidationUtil.escapeHtml(targetIp)).append("'>")
              .append("<input type='hidden' name='mode' value='").append(isBlacklisted ? "remove" : "add").append("'>")
              .append("<button type='submit' class='sm ").append(isBlacklisted ? "ghost" : "danger").append("'>")
              .append(isBlacklisted ? "Remove from Blacklist" : "Blacklist IP").append("</button></form>")
              .append("</div></div>")
              .append("<section class='metric-strip' style='margin-bottom:0'>")
              .append("<div class='metric-cell'><div class='metric-kicker'>Total Requests</div><div class='metric-num'>").append(ipProfile.totalRequests()).append("</div></div>")
              .append("<div class='metric-cell'><div class='metric-kicker'>Failed Logins</div><div class='metric-num crit'>").append(ipProfile.failedLogins()).append("</div></div>")
              .append("<div class='metric-cell'><div class='metric-kicker'>Unique Ports</div><div class='metric-num ok'>").append(ipProfile.uniquePorts().size()).append("</div><div class='metric-foot'>").append(ipProfile.uniquePorts()).append("</div></div>")
              .append("<div class='metric-cell'><div class='metric-kicker'>Total Volume</div><div class='metric-num'>").append(ValidationUtil.formatBytes(ipProfile.totalBytes())).append("</div></div>")
              .append("</section></div>");
        }

        if (allAlerts.isEmpty() && relatedLogs.isEmpty()) {
            return sb.append("<div class='surface-card'>")
                .append(LayoutView.emptyState("No Incidents or Logs to Investigate",
                    "Ingest logs, run detection, or execute a simulation scenario first.",
                    "/simulation", "Simulation Lab"))
                .append("</div>").toString();
        }

        sb.append("<section class='split-35-65'>");

        // Left Master Queue
        sb.append("<div class='surface-card'><div class='card-head'><div><h3>Incident Queue</h3>")
          .append("<p class='card-sub'>").append(allAlerts.size()).append(" recorded alert(s)</p></div></div>");
        if (allAlerts.isEmpty()) {
            sb.append("<p class='card-sub'>No alerts generated yet for this workspace.</p>");
        } else {
            sb.append("<div style='display:flex;flex-direction:column;gap:8px;max-height:680px;overflow-y:auto'>");
            for (Alert a : allAlerts) {
                boolean isSel = selected != null && a.getId() == selected.getId();
                String bg = isSel ? "var(--accent-soft)" : "var(--bg-inset)";
                String border = isSel ? "var(--cyan)" : "var(--border)";
                sb.append("<a href='/investigations?id=").append(a.getId())
                  .append("' style='display:block;padding:12px 14px;border-radius:10px;background:").append(bg)
                  .append(";border:1px solid ").append(border).append(";color:var(--text-body)'>")
                  .append("<div style='display:flex;justify-content:space-between;align-items:center;gap:8px'>")
                  .append("<span class='mono' style='font-weight:700;color:var(--text)'>").append(a.getFormattedAlertCode()).append("</span>")
                  .append(LayoutView.severityBadge(a.getSeverity().name())).append("</div>")
                  .append("<div style='font-weight:600;margin-top:4px;color:var(--text)'>").append(ValidationUtil.escapeHtml(a.getThreatCategory())).append("</div>")
                  .append("<div style='display:flex;justify-content:space-between;font-size:12px;color:var(--muted);margin-top:5px'>")
                  .append("<span class='mono'>").append(ValidationUtil.escapeHtml(a.getSourceIp())).append("</span>")
                  .append("<span>").append(a.getStatus().name()).append(" &bull; Risk ").append(a.getRiskScore()).append("</span></div></a>");
            }
            sb.append("</div>");
        }
        sb.append("</div>");

        // Right Detail Workspace
        sb.append("<div style='display:flex;flex-direction:column;gap:22px'>");

        if (selected != null) {
            sb.append("<div class='surface-card' style='margin-bottom:0'><div class='card-head'><div><h3>").append(selected.getFormattedAlertCode())
              .append(" &mdash; ").append(ValidationUtil.escapeHtml(selected.getThreatCategory())).append("</h3>")
              .append("<p class='card-sub'>Detected ").append(selected.getDetectionTimestamp().format(TIME_FMT))
              .append(" &middot; Source IP: <code>").append(ValidationUtil.escapeHtml(selected.getSourceIp())).append("</code></p></div>")
              .append("<div style='display:flex;gap:8px;align-items:center'>").append(LayoutView.severityBadge(selected.getSeverity().name()))
              .append(LayoutView.statusBadge(selected.getStatus().name())).append("</div></div>")

              .append("<div class='split-3' style='margin-bottom:18px'>")
              .append("<div class='mini-stat'><div class='label'>Risk Score</div><div class='val'>").append(selected.getRiskScore()).append(" / 100</div></div>")
              .append("<div class='mini-stat'><div class='label'>Assigned Analyst</div><div class='val' style='font-size:18px'>").append(ValidationUtil.escapeHtml(selected.getAssignedTo())).append("</div></div>")
              .append("<div class='mini-stat'><div class='label'>Related Logs</div><div class='val'>").append(relatedLogs.size()).append("</div></div>")
              .append("</div>")

              .append("<div style='padding:14px 16px;border-radius:10px;background:var(--bg-inset);border:1px solid var(--border);margin-bottom:12px'>")
              .append("<div style='font-size:11px;text-transform:uppercase;color:var(--muted);font-weight:700;margin-bottom:4px'>Detection Reason</div>")
              .append("<div>").append(ValidationUtil.escapeHtml(selected.getDescription())).append("</div></div>")

              .append("<div style='padding:14px 16px;border-radius:10px;background:var(--accent-soft);border:1px solid var(--border-cyan);margin-bottom:18px'>")
              .append("<div style='font-size:11px;text-transform:uppercase;color:var(--cyan);font-weight:700;margin-bottom:4px'>Recommended Defensive Action</div>")
              .append("<div>").append(ValidationUtil.escapeHtml(selected.getRecommendedAction())).append("</div></div>")

              .append("<div class='action-row'>")
              .append("<form method='post' action='/investigations/quick'><input type='hidden' name='id' value='").append(selected.getId())
              .append("'><input type='hidden' name='action' value='INVESTIGATING'><button type='submit' class='sage sm'>Mark Investigating</button></form>")
              .append("<form method='post' action='/investigations/quick'><input type='hidden' name='id' value='").append(selected.getId())
              .append("'><input type='hidden' name='action' value='RESOLVED'><button type='submit' class='ok sm'>Resolve Incident</button></form>")
              .append("</div>")

              .append("<form method='post' action='/investigations/update'>")
              .append("<input type='hidden' name='id' value='").append(selected.getId()).append("'>")
              .append("<div class='split-3' style='margin-bottom:0;gap:12px'>")
              .append("<div><label>Severity</label><select name='severity'>")
              .append(opt("CRITICAL", selected.getSeverity().name())).append(opt("HIGH", selected.getSeverity().name()))
              .append(opt("MEDIUM", selected.getSeverity().name())).append(opt("LOW", selected.getSeverity().name())).append("</select></div>")
              .append("<div><label>Status</label><select name='status'>")
              .append(opt(AlertStatus.NEW.name(), selected.getStatus().name())).append(opt(AlertStatus.INVESTIGATING.name(), selected.getStatus().name()))
              .append(opt(AlertStatus.CONTAINED.name(), selected.getStatus().name())).append(opt(AlertStatus.RESOLVED.name(), selected.getStatus().name())).append("</select></div>")
              .append("<div><label>Assigned Analyst</label><input name='assignedTo' value='").append(ValidationUtil.escapeHtml(selected.getAssignedTo())).append("'></div></div>")
              .append("<label>Investigation Notes</label><textarea name='notes' rows='3' placeholder='Document triage observations or containment actions...'>")
              .append(ValidationUtil.escapeHtml(selected.getInvestigationNotes())).append("</textarea>")
              .append("<button type='submit'>Save Investigation Update</button></form></div>");
        }

        // Related Network Activity & Activity History
        sb.append("<div class='split-50-50'>");
        sb.append("<div class='surface-card'><div class='card-head'><div><h3>Related Network Activity</h3><p class='card-sub'>Events from ")
          .append(ValidationUtil.escapeHtml(targetIp)).append("</p></div></div>");
        if (relatedLogs.isEmpty()) {
            sb.append("<p class='card-sub'>No matching log records found for this IP.</p>");
        } else {
            sb.append("<table><thead><tr><th>Time</th><th>Target</th><th>Activity</th><th>Origin</th></tr></thead><tbody>");
            int max = Math.min(10, relatedLogs.size());
            for (int i = 0; i < max; i++) {
                LogRecord r = relatedLogs.get(i);
                sb.append("<tr><td>").append(r.getTimestamp().format(TIME_FMT)).append("</td>")
                  .append("<td class='mono'>").append(ValidationUtil.escapeHtml(r.getDestinationIp())).append(":").append(r.getDestinationPort()).append("</td>")
                  .append("<td><code>").append(ValidationUtil.escapeHtml(r.getActivityType())).append("</code></td>")
                  .append("<td>").append(LayoutView.statusBadge(r.getDataOrigin())).append("</td></tr>");
            }
            sb.append("</tbody></table>");
        }
        sb.append("</div>");

        sb.append("<div class='surface-card'><div class='card-head'><div><h3>Incident Activity History</h3><p class='card-sub'>Audit trail of actions &amp; notes</p></div></div>");
        if (selected == null) {
            sb.append("<p class='card-sub'>Select an alert to view its investigation timeline.</p>");
        } else {
            sb.append("<ul class='timeline'>");
            for (String item : selected.getActivityHistory()) {
                sb.append("<li>").append(ValidationUtil.escapeHtml(item)).append("</li>");
            }
            sb.append("</ul>");
        }
        sb.append("</div></div></div></section>");
        return sb.toString();
    }

    private static String opt(String val, String current) {
        return "<option value='" + val + "'" + (val.equalsIgnoreCase(current) ? " selected" : "") + ">" + val + "</option>";
    }
}
