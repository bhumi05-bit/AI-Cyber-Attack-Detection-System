package com.cyberguard.repository;

import com.cyberguard.model.Admin;
import java.util.Optional;

/**
 * Persistence contract for administrator credentials.
 */
public interface AdminRepository {
    Optional<Admin> findAdminByUsername(String username);
    void ensureDefaultAdmin();
}
