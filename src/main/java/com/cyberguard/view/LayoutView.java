package com.cyberguard.view;

import com.cyberguard.util.ValidationUtil;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Premium Light Enterprise shell featuring a collapsible light sidebar,
 * horizontal top navigation (breadcrumbs, search, notifications, date, status, profile dropdown).
 */
public final class LayoutView {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy");

    private LayoutView() {
    }

    public static String render(
            String pageTitle,
            String activeKey,
            String flashMessage,
            boolean isError,
            String bodyHtml,
            String adminUsername,
            long activeAlertsCount,
            long criticalCount) {

        String user = ValidationUtil.isBlank(adminUsername) ? "admin" : adminUsername.trim();
        String initials = user.length() >= 2 ? user.substring(0, 2).toUpperCase() : user.toUpperCase();
        String dotClass = criticalCount > 0 ? "crit" : (activeAlertsCount > 0 ? "warn" : "");
        String postureText = criticalCount > 0
            ? "Critical Threats"
            : (activeAlertsCount > 0 ? "Attention Needed" : "System Nominal");
        String sectionGroup = groupLabelFor(activeKey);
        String todayDate = LocalDate.now().format(DATE_FMT);

        String[][][] sections = {
            {
                {"Overview"},
                {"dashboard", "Overview Dashboard", "/dashboard"},
                {"monitoring", "Live Network Monitoring", "/monitoring"},
                {"logs", "Network Activity Logs", "/logs"}
            },
            {
                {"Detection & Intel"},
                {"detection", "Threat Detection Engine", "/detection"},
                {"threat-intel", "Threat Intelligence Centre", "/threat-intel"},
                {"alerts", "Security Alerts", "/alerts"}
            },
            {
                {"Response & Lab"},
                {"investigations", "Incident Investigation", "/investigations"},
                {"blacklist", "IP Blacklist", "/blacklist"},
                {"history", "Attack History", "/history"},
                {"simulation", "Attack Simulation Lab", "/simulation"}
            },
            {
                {"Platform"},
                {"reports", "Reports & Analytics", "/reports"},
                {"system", "System Health", "/system"},
                {"settings", "Settings", "/settings"}
            }
        };

        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html lang='en'><head><meta charset='utf-8'>")
          .append("<meta name='viewport' content='width=device-width,initial-scale=1'>")
          .append("<title>").append(ValidationUtil.escapeHtml(pageTitle)).append(" | CyberGuard SOC</title>")
          .append("<script>(function(){var t=localStorage.getItem('cyberguard_theme');if(t==='light'||t==='dark'){document.documentElement.setAttribute('data-theme',t);}})();</script>")
          .append("<link rel='stylesheet' href='/style.css?v=6'>")
          .append("<script src='/app.js?v=6' defer></script>")
          .append("</head><body class='app-shell'>");

        // Light Collapsible Sidebar
        sb.append("<aside id='sidebar' class='sidebar'><div class='sb-top'>")
          .append("<div class='brand-row'><div class='brand-left'>")
          .append("<div class='brand-logo'><svg width='19' height='19' viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2.2'><path d='M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z'/></svg></div>")
          .append("<div class='brand-text'><h1>CyberGuard</h1><p>Security Operations</p></div></div>")
          .append("<button type='button' class='collapse-btn' onclick='toggleSidebarCollapse()' title='Collapse or expand sidebar' aria-label='Toggle sidebar'>")
          .append("<svg width='15' height='15' viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2'><polyline points='15 18 9 12 15 6'/></svg>")
          .append("</button></div>");

        for (String[][] section : sections) {
            sb.append("<div class='nav-label'>").append(section[0][0]).append("</div><nav class='nav-group'>");
            for (int i = 1; i < section.length; i++) {
                String[] item = section[i];
                boolean isActive = item[0].equals(activeKey);
                sb.append("<a class='nav-item ").append(isActive ? "on" : "").append("' href='").append(item[2])
                  .append("' title='").append(item[1]).append("'>")
                  .append("<span class='nl'>").append(icon(item[0])).append("<span class='nav-text'>").append(item[1]).append("</span></span>");
                if ("alerts".equals(item[0])) {
                    sb.append("<span class='nav-pill ").append(activeAlertsCount > 0 ? "warn" : "").append("'>")
                      .append(activeAlertsCount).append("</span>");
                }
                sb.append("</a>");
            }
            sb.append("</nav>");
        }
        sb.append("</div>");

        // Sidebar Admin Profile + Logout
        sb.append("<div class='side-foot'>")
          .append("<div class='admin-card'>")
          .append("<div class='admin-avatar'>").append(ValidationUtil.escapeHtml(initials)).append("</div>")
          .append("<div class='admin-meta'><div class='admin-name'>").append(ValidationUtil.escapeHtml(user)).append("</div>")
          .append("<div class='admin-role'><span class='status-dot ").append(dotClass).append("'></span><span>Administrator</span></div></div>")
          .append("</div>")
          .append("<a href='/logout' class='out-btn' title='Logout'>").append(icon("logout"))
          .append("<span class='out-text'>Sign Out</span></a>")
          .append("</div></aside>");

        // Main Area + Horizontal Top Navigation
        sb.append("<div class='app-main'>")
          .append("<header class='top-nav'>")
          .append("<div class='top-left'>")
          .append("<button type='button' class='mobile-menu-btn' onclick='toggleMobileSidebar()' aria-label='Open menu'>&#9776;</button>")
          .append("<nav class='breadcrumbs' aria-label='Breadcrumb'>")
          .append("<a href='/dashboard'>CyberGuard</a><span>/</span>")
          .append("<span>").append(ValidationUtil.escapeHtml(sectionGroup)).append("</span><span>/</span>")
          .append("<strong>").append(ValidationUtil.escapeHtml(pageTitle)).append("</strong>")
          .append("</nav></div>")

          .append("<div class='top-right'>")
          .append("<form class='top-search' method='get' action='/logs' role='search'>")
          .append("<svg viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2'><circle cx='11' cy='11' r='7'/><line x1='21' y1='21' x2='16.65' y2='16.65'/></svg>")
          .append("<input name='ip' type='search' placeholder='Search IP in logs...' aria-label='Search IP'>")
          .append("</form>")
          .append("<span class='date-chip'>").append(ValidationUtil.escapeHtml(todayDate))
          .append(" &middot; <span class='status-dot ").append(dotClass).append("'></span> ").append(ValidationUtil.escapeHtml(postureText)).append("</span>")
          .append("<button type='button' id='themeToggleBtn' class='theme-btn' onclick='toggleTheme()' title='Toggle Light / Dark Theme' aria-label='Toggle theme'>Light</button>")
          .append("<a class='notif-btn' href='/alerts' title='Security Alerts'>")
          .append("<svg width='17' height='17' viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2'><path d='M18 8a6 6 0 0 0-12 0c0 7-3 9-3 9h18s-3-2-3-9'/><path d='M13.73 21a2 2 0 0 1-3.46 0'/></svg>");
        if (activeAlertsCount > 0) {
            sb.append("<span class='notif-count'>").append(activeAlertsCount).append("</span>");
        }
        sb.append("</a>")
          .append("<div class='profile-menu'>")
          .append("<button type='button' class='profile-trigger' onclick='toggleProfileMenu(event)'>")
          .append("<span class='admin-avatar' style='width:26px;height:26px;font-size:11px'>").append(ValidationUtil.escapeHtml(initials)).append("</span>")
          .append("<span>").append(ValidationUtil.escapeHtml(user)).append("</span>")
          .append("<svg width='14' height='14' viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2'><polyline points='6 9 12 15 18 9'/></svg>")
          .append("</button>")
          .append("<div id='profileDropdown' class='profile-dropdown'>")
          .append("<a href='/investigations'>Incident Investigation</a>")
          .append("<a href='/system'>System Health</a>")
          .append("<a href='/settings'>Engine Settings</a>")
          .append("<hr><a href='/logout' class='danger-link'>Sign Out</a>")
          .append("</div></div>")
          .append("</div></header>");

        sb.append("<main class='workspace'>");
        if (!ValidationUtil.isBlank(flashMessage)) {
            sb.append("<div class='msg ").append(isError ? "bad" : "").append("'>")
              .append(ValidationUtil.escapeHtml(flashMessage)).append("</div>");
        }
        sb.append(bodyHtml).append("</main></div></body></html>");
        return sb.toString();
    }

    private static String groupLabelFor(String key) {
        return switch (key) {
            case "dashboard", "monitoring", "logs" -> "Monitoring";
            case "detection", "threat-intel", "alerts" -> "Detection & Intel";
            case "investigations", "blacklist", "history", "simulation" -> "Response & Lab";
            default -> "Platform";
        };
    }

    public static String severityBadge(String severity) {
        String s = ValidationUtil.escapeHtml(severity);
        return "<span class='b " + s + "'>" + s + "</span>";
    }

    public static String statusBadge(String status) {
        String s = ValidationUtil.escapeHtml(status);
        return "<span class='b " + s + "'>" + s + "</span>";
    }

    public static String emptyState(String title, String description, String ctaHref, String ctaLabel) {
        StringBuilder sb = new StringBuilder();
        sb.append("<div class='empty-state'>")
          .append("<svg viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='1.5'>")
          .append("<path d='M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z'/>")
          .append("<path d='M9 12l2 2 4-4'/></svg>")
          .append("<h4>").append(ValidationUtil.escapeHtml(title)).append("</h4>")
          .append("<p>").append(ValidationUtil.escapeHtml(description)).append("</p>");
        if (!ValidationUtil.isBlank(ctaHref) && !ValidationUtil.isBlank(ctaLabel)) {
            sb.append("<a class='btn sm sage' href='").append(ValidationUtil.escapeHtml(ctaHref)).append("'>")
              .append(ValidationUtil.escapeHtml(ctaLabel)).append("</a>");
        }
        sb.append("</div>");
        return sb.toString();
    }

    private static String icon(String key) {
        return switch (key) {
            case "dashboard" -> "<svg viewBox='0 0 24 24' fill='none' stroke='currentColor'><rect x='3' y='3' width='7' height='9' rx='1.5'/><rect x='14' y='3' width='7' height='5' rx='1.5'/><rect x='14' y='12' width='7' height='9' rx='1.5'/><rect x='3' y='16' width='7' height='5' rx='1.5'/></svg>";
            case "monitoring" -> "<svg viewBox='0 0 24 24' fill='none' stroke='currentColor'><polyline points='22 12 18 12 15 21 9 3 6 12 2 12'/></svg>";
            case "logs" -> "<svg viewBox='0 0 24 24' fill='none' stroke='currentColor'><path d='M4 6h16M4 12h16M4 18h10'/></svg>";
            case "detection" -> "<svg viewBox='0 0 24 24' fill='none' stroke='currentColor'><polygon points='13 2 3 14 12 14 11 22 21 10 12 10 13 2'/></svg>";
            case "threat-intel" -> "<svg viewBox='0 0 24 24' fill='none' stroke='currentColor'><circle cx='12' cy='12' r='9'/><line x1='2' y1='12' x2='22' y2='12'/><path d='M12 3a14 14 0 0 1 0 18 14 14 0 0 1 0-18z'/></svg>";
            case "alerts" -> "<svg viewBox='0 0 24 24' fill='none' stroke='currentColor'><path d='M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z'/><line x1='12' y1='9' x2='12' y2='13'/><line x1='12' y1='17' x2='12.01' y2='17'/></svg>";
            case "investigations" -> "<svg viewBox='0 0 24 24' fill='none' stroke='currentColor'><circle cx='11' cy='11' r='7'/><line x1='21' y1='21' x2='16.65' y2='16.65'/></svg>";
            case "blacklist" -> "<svg viewBox='0 0 24 24' fill='none' stroke='currentColor'><circle cx='12' cy='12' r='9'/><line x1='4.93' y1='4.93' x2='19.07' y2='19.07'/></svg>";
            case "history" -> "<svg viewBox='0 0 24 24' fill='none' stroke='currentColor'><circle cx='12' cy='12' r='9'/><polyline points='12 7 12 12 15 15'/></svg>";
            case "simulation" -> "<svg viewBox='0 0 24 24' fill='none' stroke='currentColor'><polygon points='5 3 19 12 5 21 5 3'/></svg>";
            case "reports" -> "<svg viewBox='0 0 24 24' fill='none' stroke='currentColor'><path d='M3 3v18h18'/><path d='M7 15l4-4 4 3 5-6'/></svg>";
            case "system" -> "<svg viewBox='0 0 24 24' fill='none' stroke='currentColor'><rect x='2' y='3' width='20' height='14' rx='2'/><line x1='8' y1='21' x2='16' y2='21'/><line x1='12' y1='17' x2='12' y2='21'/></svg>";
            case "settings" -> "<svg viewBox='0 0 24 24' fill='none' stroke='currentColor'><circle cx='12' cy='12' r='3'/><path d='M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 1 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-4 0v-.09a1.65 1.65 0 0 0-1-1.51 1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 1 1-2.83-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1 0-4h.09a1.65 1.65 0 0 0 1.51-1 1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 1 1 2.83-2.83l.06.06a1.65 1.65 0 0 0 1.82.33h.01a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 4 0v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 1 1 2.83 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82v.01a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1z'/></svg>";
            case "logout" -> "<svg width='16' height='16' viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2'><path d='M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4'/><polyline points='16 17 21 12 16 7'/><line x1='21' y1='12' x2='9' y2='12'/></svg>";
            default -> "";
        };
    }
}
