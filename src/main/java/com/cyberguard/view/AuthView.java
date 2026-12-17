package com.cyberguard.view;

import com.cyberguard.util.ValidationUtil;

/**
 * Editorial Split-Panel Light Enterprise Sign-In Page.
 */
public final class AuthView {
    private AuthView() {
    }

    public static String renderLogin(String errorMessage) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html lang='en'><head><meta charset='utf-8'>")
          .append("<meta name='viewport' content='width=device-width,initial-scale=1'>")
          .append("<title>Sign In | CyberGuard SOC</title>")
          .append("<script>(function(){var t=localStorage.getItem('cyberguard_theme');if(t==='light'||t==='dark'){document.documentElement.setAttribute('data-theme',t);}})();</script>")
          .append("<link rel='stylesheet' href='/style.css?v=6'>")
          .append("<script src='/app.js?v=6' defer></script>")
          .append("</head><body class='login-page'>")
          .append("<button type='button' id='themeToggleBtn' class='theme-btn login-theme-btn' onclick='toggleTheme()' title='Toggle Light / Dark Theme' aria-label='Toggle theme'>Light</button>");

        sb.append("<section class='login-brand-pane'>")
          .append("<div>")
          .append("<div style='display:inline-flex;align-items:center;gap:10px;background:var(--accent-soft);border:1px solid var(--border-cyan);color:var(--cyan);padding:8px 14px;border-radius:999px;font-size:12.5px;font-weight:600'>")
          .append("<svg width='18' height='18' viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2.2'><path d='M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z'/></svg>")
          .append("CyberGuard Enterprise SOC</div>")
          .append("<h1>Intelligent Threat Visibility &amp; Incident Control</h1>")
          .append("<p>Monitor network activity, run explainable heuristic threat detection, triage incidents, and generate audit-ready security reports from one unified workspace.</p>")
          .append("<ul class='login-features'>")
          .append("<li>&#10003;&nbsp;&nbsp;Real-time log ingestion &amp; controlled simulated telemetry</li>")
          .append("<li>&#10003;&nbsp;&nbsp;0–100 risk scoring &amp; duplicate-suppressed alert detection</li>")
          .append("<li>&#10003;&nbsp;&nbsp;Incident investigation history, CSV &amp; PDF exports</li>")
          .append("</ul></div>")
          .append("<div style='font-size:12.5px;color:var(--muted)'>Core Java &bull; Collections &bull; Streams &bull; Persistent File/JDBC Storage</div>")
          .append("</section>");

        sb.append("<section class='login-form-pane'><div class='login-card'>")
          .append("<h2>Operator Sign In</h2>")
          .append("<p class='sub'>Enter your administrator credentials to access CyberGuard.</p>");

        if (!ValidationUtil.isBlank(errorMessage)) {
            sb.append("<div class='msg bad'>").append(ValidationUtil.escapeHtml(errorMessage)).append("</div>");
        }
        sb.append("<div id='clientLoginErr' class='msg bad' style='display:none'></div>");

        sb.append("<form method='post' action='/login' onsubmit='return validateLoginForm(this)' novalidate>")
          .append("<label for='usernameInput'>Username</label>")
          .append("<input id='usernameInput' name='user' type='text' autocomplete='username' placeholder='Bhumi' required autofocus>")
          .append("<label for='passwordInput'>Password</label>")
          .append("<div class='pw-wrap'>")
          .append("<input id='passwordInput' name='pass' type='password' autocomplete='current-password' placeholder='Enter password' required>")
          .append("<button type='button' id='pwToggleBtn' class='pw-toggle' onclick='togglePassword()' aria-label='Show password'>")
          .append("<svg width='18' height='18' viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2'><path d='M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z'/><circle cx='12' cy='12' r='3'/></svg>")
          .append("</button></div>")
          .append("<button type='submit' class='login-btn'>Sign In to CyberGuard</button>")
          .append("</form>")
          .append("<div class='login-hint'>Authorized Accounts: <code>Bhumi</code> / <code>hii123</code> &bull; <code>Ishika</code> / <code>hey123</code></div>")
          .append("</div></section></body></html>");
        return sb.toString();
    }
}
