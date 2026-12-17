package com.cyberguard.view;

import com.cyberguard.model.SocSettings;
import com.cyberguard.util.ValidationUtil;

/**
 * Settings (/settings) - Threshold configuration, live stream settings, and data hygiene.
 */
public final class SettingsView {
    private SettingsView() {
    }

    public static String render(SocSettings settings, String storageMode, String storageDetail) {
        return "<section class='page-header'><div><h2>Platform Settings</h2>"
            + "<p>Configure detection thresholds, live telemetry stream parameters, and persistence hygiene.</p></div></section>"

            + "<section class='split-60-40'>"
            + "<form class='surface-card' method='post' action='/settings/save'>"
            + "<div class='card-head'><div><h3>Detection Engine &amp; Stream Configuration</h3>"
            + "<p class='card-sub'>Saved persistently to <code>data/settings.dat</code> or MySQL</p></div></div>"
            + "<div class='split-50-50' style='margin-bottom:0;gap:14px'>"
            + "<div><label>Brute-Force Threshold (Failed Logins)</label>"
            + "<input name='bruteForceLimit' type='number' min='2' max='100' value='" + settings.getBruteForceLimit() + "' required></div>"
            + "<div><label>Port Scan Threshold (Distinct Ports)</label>"
            + "<input name='portScanLimit' type='number' min='2' max='100' value='" + settings.getPortScanLimit() + "' required></div></div>"
            + "<div class='split-50-50' style='margin-bottom:0;gap:14px'>"
            + "<div><label>Request Flood Threshold (Requests/IP)</label>"
            + "<input name='floodLimit' type='number' min='3' max='500' value='" + settings.getFloodLimit() + "' required></div>"
            + "<div><label>Large Transfer Threshold (MB)</label>"
            + "<input name='largeTransferMb' type='number' min='1' max='10000' value='" + settings.getLargeTransferMb() + "' required></div></div>"
            + "<div class='split-50-50' style='margin-bottom:0;gap:14px'>"
            + "<div><label>Live Monitor Auto-Stream</label><select name='liveStreamEnabled'>"
            + "<option value='false'" + (!settings.isLiveStreamEnabled() ? " selected" : "") + ">Disabled (Manual Trigger)</option>"
            + "<option value='true'" + (settings.isLiveStreamEnabled() ? " selected" : "") + ">Enabled (Auto-Refresh 10s)</option></select></div>"
            + "<div><label>Simulated Stream Batch Size</label>"
            + "<input name='liveStreamBatchSize' type='number' min='1' max='20' value='" + settings.getLiveStreamBatchSize() + "' required></div></div>"
            + "<button type='submit'>Save Configuration</button>"
            + "</form>"

            + "<div class='surface-card'><div class='card-head'><div><h3>Storage &amp; Data Hygiene</h3>"
            + "<p class='card-sub'>Active engine: <b>" + ValidationUtil.escapeHtml(storageMode) + "</b></p></div></div>"
            + "<p class='card-sub' style='margin-bottom:18px'>" + ValidationUtil.escapeHtml(storageDetail) + "</p>"
            + "<div style='display:flex;flex-direction:column;gap:12px'>"
            + "<form method='post' action='/settings/reload-db' style='margin:0'>"
            + "<button type='submit' class='ghost' style='margin-top:0;width:100%'>Reload db.properties &amp; Test MySQL</button></form>"
            + "<form method='post' action='/simulation/clear-sim' style='margin:0' onsubmit=\"return confirm('Clear SIMULATED logs only? Real logs will be preserved.')\">"
            + "<button type='submit' class='sage' style='margin-top:0;width:100%'>Clear Simulated Telemetry Only</button></form>"
            + "<form method='post' action='/settings/clear-alerts' style='margin:0' onsubmit=\"return confirm('Clear all stored security alerts?')\">"
            + "<button type='submit' class='danger' style='margin-top:0;width:100%'>Clear All Alerts &amp; History</button></form>"
            + "</div></div></section>";
    }
}
