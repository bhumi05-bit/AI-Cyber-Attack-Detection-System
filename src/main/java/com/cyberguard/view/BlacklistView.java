package com.cyberguard.view;

import com.cyberguard.util.ValidationUtil;

import java.util.Map;
import java.util.Set;

/**
 * IP Blacklist Management (/blacklist) - Split registry table + Add IPv4 rule form.
 */
public final class BlacklistView {
    private BlacklistView() {
    }

    public static String render(Set<String> blacklist, Map<String, Long> hitCounts) {
        StringBuilder sb = new StringBuilder();
        sb.append("<section class='page-header'><div><h2>IP Blacklist Management</h2>")
          .append("<p>Maintain blocked IPv4 indicators stored in a sorted <code>TreeSet</code> and checked during every scan.</p></div></section>");

        sb.append("<div class='split-60-40'>");

        sb.append("<div class='surface-card'><div class='card-head'><div><h3>Blacklisted IP Addresses</h3>")
          .append("<p class='card-sub'>Traffic from listed addresses triggers a CRITICAL alert (Risk 90-100)</p></div>")
          .append("<span class='nav-pill'>").append(blacklist.size()).append(" Entries</span></div>");

        if (blacklist.isEmpty()) {
            sb.append(LayoutView.emptyState("No Blacklisted IPs",
                "Add suspicious IPv4 addresses on the right to flag matching traffic automatically.", null, null)).append("</div>");
        } else {
            sb.append("<table><thead><tr><th>IPv4 Address</th><th>Matched Log Hits</th><th>Action</th></tr></thead><tbody>");
            for (String ip : blacklist) {
                long hits = hitCounts.getOrDefault(ip, 0L);
                sb.append("<tr><td class='mono'><b>").append(ValidationUtil.escapeHtml(ip)).append("</b></td>")
                  .append("<td>").append(hits > 0
                      ? "<span class='b CRITICAL'>" + hits + " hit(s)</span>"
                      : "<span style='color:var(--muted)'>0 hits</span>").append("</td>")
                  .append("<td><form method='post' action='/blacklist/remove' style='margin:0'>")
                  .append("<input type='hidden' name='ip' value='").append(ValidationUtil.escapeHtml(ip)).append("'>")
                  .append("<button type='submit' class='sm danger'>Remove</button></form></td></tr>");
            }
            sb.append("</tbody></table></div>");
        }

        sb.append("<form class='surface-card' method='post' action='/blacklist'>"
          + "<div class='card-head'><div><h3>Add IP to Blacklist</h3>"
          + "<p class='card-sub'>Validated IPv4 addresses persist across restarts</p></div></div>"
          + "<label for='blIp'>IPv4 Address</label>"
          + "<input id='blIp' name='ip' placeholder='e.g. 198.51.100.77' required>"
          + "<div class='field-hint'>Must be a valid IPv4 address (four octets 0-255).</div>"
          + "<input type='hidden' name='returnTo' value='/blacklist'>"
          + "<button type='submit' class='danger'>Add IP to Blacklist</button>"
          + "</form></div>");

        return sb.toString();
    }
}
