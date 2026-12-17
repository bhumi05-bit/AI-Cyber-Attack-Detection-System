package com.cyberguard.util;

import com.cyberguard.model.Alert;
import com.cyberguard.model.ReportSummary;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Dependency-free pure Java PDF 1.4 report generator for CyberGuard SOC Reports.
 * Generates valid multi-page PDF documents with accurate xref byte offsets.
 */
public final class PdfReportUtil {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm:ss");

    private PdfReportUtil() {
    }

    public static byte[] generateSocReportPdf(ReportSummary summary, List<Alert> alerts) {
        List<String> lines = new ArrayList<>();
        lines.add("CYBERGUARD SOC - SECURITY ANALYTICS & INCIDENT REPORT");
        lines.add("Generated At: " + LocalDateTime.now().format(FMT));
        lines.add("----------------------------------------------------------------------");
        lines.add("EXECUTIVE SUMMARY");
        lines.add("  Total Network Events Analyzed : " + summary.getTotalLogsAnalyzed()
            + " (Real: " + summary.getRealEventsCount() + ", Simulated: " + summary.getSimulatedEventsCount() + ")");
        lines.add("  Total Traffic Volume          : " + ValidationUtil.formatBytes(summary.getTotalTrafficBytes()));
        lines.add("  Unique Source IP Addresses    : " + summary.getTotalUniqueIps());
        lines.add("  Total Security Alerts         : " + summary.getTotalAlertsGenerated());
        lines.add("  Open / Unresolved Alerts      : " + summary.getUnresolvedAlerts()
            + " (Investigating: " + summary.getInvestigatingAlerts() + ")");
        lines.add("  Resolved Incidents            : " + summary.getResolvedAlerts());
        lines.add("  Critical Threats              : " + summary.getCriticalAlerts());
        lines.add("");
        lines.add("THREAT SEVERITY BREAKDOWN");
        for (Map.Entry<String, Long> e : summary.getAlertsBySeverity().entrySet()) {
            lines.add(String.format("  %-12s : %d", e.getKey(), e.getValue()));
        }
        lines.add("");
        lines.add("MOST FREQUENTLY FLAGGED IP ADDRESSES");
        if (summary.getTopSuspiciousIps().isEmpty()) {
            lines.add("  No suspicious IP addresses flagged yet.");
        } else {
            for (Map.Entry<String, Long> e : summary.getTopSuspiciousIps()) {
                lines.add(String.format("  %-18s -> %d alert(s)", e.getKey(), e.getValue()));
            }
        }
        lines.add("");
        lines.add("DETECTION HISTORY & ALERT LOG (" + alerts.size() + " records)");
        lines.add("----------------------------------------------------------------------");
        if (alerts.isEmpty()) {
            lines.add("  No alerts recorded.");
        } else {
            int limit = Math.min(alerts.size(), 60);
            for (int i = 0; i < limit; i++) {
                Alert a = alerts.get(i);
                lines.add(String.format("%s | %-8s | Risk:%3d | %-15s | %-20s | %s",
                    a.getFormattedAlertCode(), a.getSeverity(), a.getRiskScore(),
                    a.getSourceIp(), a.getStatus(), truncate(a.getThreatCategory(), 24)));
                lines.add("    Reason: " + truncate(a.getDescription(), 78));
            }
        }

        // Paginate ~44 lines per page
        List<List<String>> pages = new ArrayList<>();
        for (int i = 0; i < lines.size(); i += 44) {
            pages.add(lines.subList(i, Math.min(i + 44, lines.size())));
        }
        if (pages.isEmpty()) {
            pages.add(List.of("CyberGuard SOC Report - No Data"));
        }
        return buildPdfDocument(pages);
    }

    private static byte[] buildPdfDocument(List<List<String>> pages) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            List<Integer> offsets = new ArrayList<>();
            writeAscii(out, "%PDF-1.4\n");

            int pageCount = pages.size();
            int fontObjNum = 3 + pageCount * 2;
            int boldFontObjNum = fontObjNum + 1;

            // 1: Catalog
            offsets.add(out.size());
            writeAscii(out, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

            // 2: Pages
            offsets.add(out.size());
            StringBuilder kids = new StringBuilder();
            for (int i = 0; i < pageCount; i++) {
                kids.append(3 + i * 2).append(" 0 R ");
            }
            writeAscii(out, "2 0 obj\n<< /Type /Pages /Kids [ " + kids + "] /Count " + pageCount + " >>\nendobj\n");

            // Page + Content Stream objects
            for (int i = 0; i < pageCount; i++) {
                int pageObj = 3 + i * 2;
                int contentObj = pageObj + 1;

                offsets.add(out.size());
                writeAscii(out, pageObj + " 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] "
                    + "/Resources << /Font << /F1 " + fontObjNum + " 0 R /F2 " + boldFontObjNum + " 0 R >> >> "
                    + "/Contents " + contentObj + " 0 R >>\nendobj\n");

                String stream = buildPageStream(pages.get(i), i + 1, pageCount);
                byte[] streamBytes = stream.getBytes(StandardCharsets.US_ASCII);
                offsets.add(out.size());
                writeAscii(out, contentObj + " 0 obj\n<< /Length " + streamBytes.length + " >>\nstream\n");
                out.write(streamBytes);
                writeAscii(out, "\nendstream\nendobj\n");
            }

            // Font objects
            offsets.add(out.size());
            writeAscii(out, fontObjNum + " 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Courier >>\nendobj\n");
            offsets.add(out.size());
            writeAscii(out, boldFontObjNum + " 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Courier-Bold >>\nendobj\n");

            int xrefStart = out.size();
            int totalObjects = offsets.size() + 1;
            writeAscii(out, "xref\n0 " + totalObjects + "\n");
            writeAscii(out, "0000000000 65535 f \n");
            for (int offset : offsets) {
                writeAscii(out, String.format("%010d 00000 n \n", offset));
            }
            writeAscii(out, "trailer\n<< /Size " + totalObjects + " /Root 1 0 R >>\nstartxref\n" + xrefStart + "\n%%EOF\n");
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Unable to build PDF report", e);
        }
    }

    private static String buildPageStream(List<String> lines, int pageNum, int totalPages) {
        StringBuilder sb = new StringBuilder();
        sb.append("BT\n/F2 11 Tf\n40 752 Td\n14 TL\n");
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (i == 1) {
                sb.append("/F1 9.5 Tf\n");
            }
            sb.append("(").append(escapePdfText(line)).append(") Tj T*\n");
        }
        sb.append("ET\nBT\n/F1 8.5 Tf\n40 28 Td\n(CyberGuard SOC Report - Page ")
          .append(pageNum).append(" of ").append(totalPages).append(") Tj\nET");
        return sb.toString();
    }

    private static void writeAscii(ByteArrayOutputStream out, String s) throws IOException {
        out.write(s.getBytes(StandardCharsets.US_ASCII));
    }

    private static String escapePdfText(String s) {
        if (s == null) return "";
        StringBuilder out = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < 32 || c > 126) c = ' ';
            if (c == '\\' || c == '(' || c == ')') {
                out.append('\\');
            }
            out.append(c);
        }
        return out.toString();
    }

    private static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 3) + "...";
    }
}
