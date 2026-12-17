package com.cyberguard.repository;

import com.cyberguard.model.ThreatIntelRecord;
import java.util.List;
import java.util.Optional;

/**
 * Persistence contract for local threat intelligence indicators.
 */
public interface ThreatIntelRepository {
    List<ThreatIntelRecord> findAllIntel();
    Optional<ThreatIntelRecord> findIntelByIp(String ip);
    void saveIntel(ThreatIntelRecord record);
    boolean removeIntel(String ip);
}
