package com.cyberguard.repository;

import com.cyberguard.model.SocSettings;

/**
 * Persistence contract for configurable SOC detection thresholds and telemetry options.
 */
public interface SettingsRepository {
    SocSettings loadSettings();
    void saveSettings(SocSettings settings);
}
