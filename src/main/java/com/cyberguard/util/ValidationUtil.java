package com.cyberguard.util;

import java.util.Set;
import java.util.regex.Pattern;

/**
 * Centralized input validation, formatting, and XSS-safe HTML escaping utilities.
 */
public final class ValidationUtil {
    private static final Pattern IPV4_PATTERN = Pattern.compile(
        "^((25[0-5]|2[0-4]\\d|1?\\d?\\d)\\.){3}(25[0-5]|2[0-4]\\d|1?\\d?\\d)$"
    );

    public static final Set<String> VALID_PROTOCOLS = Set.of("TCP", "UDP", "ICMP", "HTTP", "HTTPS");
    public static final Set<String> VALID_ACTIVITIES = Set.of("CONNECT", "LOGIN_FAILED", "LOGIN_SUCCESS", "DATA_TRANSFER");

    private ValidationUtil() {
    }

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean isValidIp(String ip) {
        return ip != null && IPV4_PATTERN.matcher(ip.trim()).matches();
    }

    public static boolean isValidPort(int port) {
        return port >= 1 && port <= 65535;
    }

    public static boolean isValidProtocol(String protocol) {
        return protocol != null && VALID_PROTOCOLS.contains(protocol.trim().toUpperCase());
    }

    public static boolean isValidActivity(String activity) {
        return activity != null && VALID_ACTIVITIES.contains(activity.trim().toUpperCase());
    }

    public static int parseIntOrDefault(String raw, int fallback) {
        if (isBlank(raw)) {
            return fallback;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    /** Escapes HTML special characters to prevent XSS in rendered views. */
    public static String escapeHtml(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    /** Formats byte counts into readable B / KB / MB / GB strings. */
    public static String formatBytes(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        }
        double kb = bytes / 1024.0;
        if (kb < 1024) {
            return String.format("%.1f KB", kb);
        }
        double mb = kb / 1024.0;
        if (mb < 1024) {
            return String.format("%.2f MB", mb);
        }
        double gb = mb / 1024.0;
        return String.format("%.2f GB", gb);
    }

    /** Escapes a text field for safe single-line storage using backslash encoding. */
    public static String encodeField(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\\", "\\\\")
                .replace("|", "\\p")
                .replace("\r", "")
                .replace("\n", "\\n");
    }

    /** Reverses encodeField during file persistence loading. */
    public static String decodeField(String s) {
        if (s == null || s.isEmpty()) {
            return "";
        }
        StringBuilder out = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char next = s.charAt(i + 1);
                if (next == 'p') {
                    out.append('|');
                    i++;
                    continue;
                } else if (next == 'n') {
                    out.append('\n');
                    i++;
                    continue;
                } else if (next == '\\') {
                    out.append('\\');
                    i++;
                    continue;
                }
            }
            out.append(c);
        }
        return out.toString();
    }
}
