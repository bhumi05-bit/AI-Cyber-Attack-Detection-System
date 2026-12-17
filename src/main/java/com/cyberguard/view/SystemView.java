package com.cyberguard.view;

import com.cyberguard.util.ValidationUtil;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * System Health Monitor (/system) - Subsystem Diagnostic Table + Runtime Resource Split.
 */
public final class SystemView {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm:ss");

    private SystemView() {
    }

    public static String render(
            boolean serverHealthy,
            boolean engineHealthy,
            boolean storageHealthy,
            String storageMode,
            String storageDetail,
            boolean jdbcActive,
            int activeSessions,
            int workerThreads,
            long usedMemoryMb,
            long maxMemoryMb,
            long totalRecordsProcessed,
            long alertCount,
            int blacklistCount,
            LocalDateTime lastScan,
            int totalScans,
            long uptimeSeconds) {

        String javaVersion = System.getProperty("java.version", "Unknown");
        String osName = System.getProperty("os.name", "Unknown") + " (" + System.getProperty("os.arch", "") + ")";
        String lastScanStr = lastScan == null ? "No scan executed in this session" : lastScan.format(TIME_FMT);
        String uptimeStr = formatUptime(uptimeSeconds);
        long heapPct = maxMemoryMb <= 0 ? 0 : Math.min(100, Math.round((usedMemoryMb * 100.0) / maxMemoryMb));

        return "<section class='page-header'><div><h2>System Health Monitor</h2>"
            + "<p>Live runtime diagnostics computed directly from JVM, storage writability, and detection services.</p></div>"
            + "<div class='header-actions'><a class='btn ghost' style='margin-top:0' href='/settings'>Engine Settings</a></div></section>"

            + "<div class='surface-card'><div class='card-head'><div><h3>Live Subsystem Health Checks</h3>"
            + "<p class='card-sub'>" + ValidationUtil.escapeHtml(storageDetail) + "</p></div></div>"
            + "<table><thead><tr><th>Subsystem</th><th>Live Status</th><th>Measured Diagnostics</th></tr></thead><tbody>"
            + row("Backend HTTP Server", serverHealthy ? "ONLINE" : "OFFLINE", serverHealthy,
                workerThreads + " worker threads &bull; " + activeSessions + " active session(s)")
            + row("Threat Detection Engine", engineHealthy ? "READY" : "UNAVAILABLE", engineHealthy,
                totalScans + " scan(s) completed &bull; Last scan: " + lastScanStr)
            + row("Persistence Storage (" + storageMode + ")", storageHealthy ? "HEALTHY" : "DEGRADED", storageHealthy,
                jdbcActive ? "MySQL JDBC connection verified" : (storageHealthy ? "Atomic file directory writable" : "Directory write verification failed"))
            + "</tbody></table></div>"

            + "<section class='split-50-50'>"
            + "<div class='surface-card'><div class='card-head'><div><h3>Runtime &amp; Uptime</h3>"
            + "<p class='card-sub'>JVM process telemetry</p></div></div>"
            + "<ul class='rule-list'>"
            + "<li><div><b>Application Uptime</b><div class='card-sub'>Since server start</div></div><b>" + ValidationUtil.escapeHtml(uptimeStr) + "</b></li>"
            + "<li><div><b>Java Runtime</b><div class='card-sub'>" + ValidationUtil.escapeHtml(osName) + "</div></div><b>JDK " + ValidationUtil.escapeHtml(javaVersion) + "</b></li>"
            + "<li><div><b>CPU Cores</b><div class='card-sub'>Available to JVM</div></div><b>" + Runtime.getRuntime().availableProcessors() + " Cores</b></li>"
            + "</ul></div>"

            + "<div class='surface-card'><div class='card-head'><div><h3>Processed Records &amp; Memory</h3>"
            + "<p class='card-sub'>Live collection &amp; heap allocation</p></div></div>"
            + "<div style='margin-bottom:18px'>"
            + "<div class='bar-item-head'><span>JVM Heap Memory</span><span>" + usedMemoryMb + " MB / " + maxMemoryMb + " MB (" + heapPct + "%)</span></div>"
            + "<div class='bar-track'><div class='bar-fill' style='width:" + Math.max(4, heapPct) + "%'></div></div></div>"
            + "<ul class='rule-list'>"
            + "<li><div><b>Total Records Processed</b><div class='card-sub'>Persisted network activity logs</div></div><b>" + totalRecordsProcessed + "</b></li>"
            + "<li><div><b>Alerts &amp; Blacklist Entries</b><div class='card-sub'>Stored across repository layer</div></div><b>" + alertCount + " alerts / " + blacklistCount + " IPs</b></li>"
            + "</ul></div></section>";
    }

    private static String row(String name, String label, boolean ok, String detail) {
        return "<tr><td><b>" + ValidationUtil.escapeHtml(name) + "</b></td>"
            + "<td><span class='b " + (ok ? "LOW" : "CRITICAL") + "'>" + ValidationUtil.escapeHtml(label) + "</span></td>"
            + "<td>" + detail + "</td></tr>";
    }

    private static String formatUptime(long seconds) {
        long h = seconds / 3600;
        long m = (seconds % 3600) / 60;
        long s = seconds % 60;
        if (h > 0) return String.format("%dh %02dm %02ds", h, m, s);
        if (m > 0) return String.format("%dm %02ds", m, s);
        return s + "s";
    }
}
