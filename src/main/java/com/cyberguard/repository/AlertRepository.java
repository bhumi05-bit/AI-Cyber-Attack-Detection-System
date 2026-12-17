package com.cyberguard.repository;

import com.cyberguard.model.Alert;
import java.util.List;
import java.util.Optional;

/**
 * Persistence contract for security alerts and attack history.
 */
public interface AlertRepository {
    List<Alert> findAllAlerts();
    Optional<Alert> findAlertById(int id);
    void saveAllAlerts(List<Alert> alerts);
    void updateAlert(Alert alert);
    void clearAllAlerts();
}
