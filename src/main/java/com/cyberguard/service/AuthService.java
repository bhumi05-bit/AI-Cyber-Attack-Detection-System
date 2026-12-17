package com.cyberguard.service;

import com.cyberguard.model.Admin;
import com.cyberguard.repository.AdminRepository;
import com.cyberguard.util.SecurityUtil;
import com.cyberguard.util.ValidationUtil;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handles administrator authentication and thread-safe HTTP session management.
 */
public class AuthService {
    private static final long SESSION_TTL_SECONDS = 4 * 60 * 60; // 4 hours

    private final AdminRepository adminRepository;
    private final Map<String, SessionInfo> sessions = new ConcurrentHashMap<>();

    public AuthService(AdminRepository adminRepository) {
        this.adminRepository = adminRepository;
        this.adminRepository.ensureDefaultAdmin();
    }

    /** Validates credentials and returns a newly issued session ID on success, or null on failure. */
    public String login(String username, String password) {
        if (ValidationUtil.isBlank(username) || ValidationUtil.isBlank(password)) {
            return null;
        }
        Optional<Admin> adminOpt = adminRepository.findAdminByUsername(username.trim());
        if (adminOpt.isEmpty()) {
            return null;
        }
        Admin admin = adminOpt.get();
        if (!SecurityUtil.verifyPassword(password, admin.getPasswordHash())) {
            return null;
        }
        String sid = UUID.randomUUID().toString();
        sessions.put(sid, new SessionInfo(admin.getUsername(), admin.getFullName(), Instant.now().plusSeconds(SESSION_TTL_SECONDS)));
        return sid;
    }

    public Optional<SessionInfo> validateSession(String sessionId) {
        if (ValidationUtil.isBlank(sessionId)) {
            return Optional.empty();
        }
        SessionInfo info = sessions.get(sessionId);
        if (info == null) {
            return Optional.empty();
        }
        if (Instant.now().isAfter(info.expiresAt())) {
            sessions.remove(sessionId);
            return Optional.empty();
        }
        return Optional.of(info);
    }

    public void logout(String sessionId) {
        if (!ValidationUtil.isBlank(sessionId)) {
            sessions.remove(sessionId);
        }
    }

    public int getActiveSessionCount() {
        Instant now = Instant.now();
        sessions.entrySet().removeIf(entry -> now.isAfter(entry.getValue().expiresAt()));
        return sessions.size();
    }

    public record SessionInfo(String username, String fullName, Instant expiresAt) {
    }
}
