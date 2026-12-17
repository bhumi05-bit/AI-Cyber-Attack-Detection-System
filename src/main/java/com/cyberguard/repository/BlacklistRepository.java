package com.cyberguard.repository;

import java.util.Set;

/**
 * Persistence contract for blacklisted IPv4 addresses.
 */
public interface BlacklistRepository {
    Set<String> findAllBlacklistedIps();
    boolean addBlacklistedIp(String ip);
    boolean removeBlacklistedIp(String ip);
    boolean isBlacklisted(String ip);
}
