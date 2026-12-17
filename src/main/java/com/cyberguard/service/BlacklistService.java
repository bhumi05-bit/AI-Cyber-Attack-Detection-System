package com.cyberguard.service;

import com.cyberguard.model.LogRecord;
import com.cyberguard.repository.BlacklistRepository;
import com.cyberguard.repository.LogRepository;
import com.cyberguard.util.ValidationUtil;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Manages blacklisted IPv4 addresses and correlates blacklist hits against network logs.
 */
public class BlacklistService {
    private final BlacklistRepository blacklistRepository;
    private final LogRepository logRepository;

    public BlacklistService(BlacklistRepository blacklistRepository, LogRepository logRepository) {
        this.blacklistRepository = blacklistRepository;
        this.logRepository = logRepository;
    }

    public Set<String> getAllBlacklistedIps() {
        return blacklistRepository.findAllBlacklistedIps();
    }

    public boolean isBlacklisted(String ip) {
        return blacklistRepository.isBlacklisted(ip);
    }

    /** Validates IPv4 syntax and adds it to the blacklist. Returns null on success or error message. */
    public String addIp(String ipRaw) {
        if (ValidationUtil.isBlank(ipRaw)) {
            return "Please enter an IPv4 address to blacklist.";
        }
        String ip = ipRaw.trim();
        if (!ValidationUtil.isValidIp(ip)) {
            return "Invalid IPv4 address: " + ip;
        }
        boolean added = blacklistRepository.addBlacklistedIp(ip);
        return added ? null : "IP address " + ip + " is already in the blacklist.";
    }

    public boolean removeIp(String ipRaw) {
        if (ValidationUtil.isBlank(ipRaw)) {
            return false;
        }
        return blacklistRepository.removeBlacklistedIp(ipRaw.trim());
    }

    /** Uses Java Streams to count how many logged events originate from each blacklisted IP. */
    public Map<String, Long> getHitCountsByIp() {
        Set<String> blocked = blacklistRepository.findAllBlacklistedIps();
        return logRepository.findAllLogs().stream()
            .filter(r -> blocked.contains(r.getSourceIp()))
            .collect(Collectors.groupingBy(LogRecord::getSourceIp, Collectors.counting()));
    }
}
