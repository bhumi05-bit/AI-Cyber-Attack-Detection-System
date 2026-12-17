package com.cyberguard.controller;

import com.cyberguard.model.SimulationResult;
import com.cyberguard.service.AlertService;
import com.cyberguard.service.LogService;
import com.cyberguard.service.SimulationService;
import com.cyberguard.util.HttpUtil;
import com.cyberguard.view.LayoutView;
import com.cyberguard.view.SimulationView;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Map;

/**
 * Handles Attack Simulation Lab routes (/simulation, /simulation/run, /simulation/clear-sim).
 */
public class SimulationController {
    private final SimulationService simulationService;
    private final LogService logService;
    private final AlertService alertService;

    public SimulationController(SimulationService simulationService, LogService logService, AlertService alertService) {
        this.simulationService = simulationService;
        this.logService = logService;
        this.alertService = alertService;
    }

    public void showSimulationPage(HttpExchange ex, String username, String msg, boolean isError) throws IOException {
        String body = SimulationView.render(simulationService.getLastResult());
        String html = LayoutView.render(
            "Attack Simulation Lab",
            "simulation",
            msg,
            isError,
            body,
            username,
            alertService.countActiveAlerts(),
            alertService.countActiveCriticalThreats()
        );
        HttpUtil.send(ex, 200, "text/html", html);
    }

    public void handleRunScenario(HttpExchange ex) throws IOException {
        Map<String, String> form = HttpUtil.parseFormOrQuery(HttpUtil.readBody(ex));
        String scenario = form.getOrDefault("scenario", "suspicious-login");
        SimulationResult result = simulationService.runScenario(scenario);
        HttpUtil.redirectWithFlash(
            ex,
            "/simulation",
            "Executed '" + result.scenarioTitle() + "': " + result.eventsGenerated()
                + " events processed by DetectionEngine (" + result.newAlertsCreated() + " new alert(s) created).",
            false
        );
    }

    public void handleClearSimulated(HttpExchange ex) throws IOException {
        logService.clearSimulatedLogs();
        HttpUtil.redirectWithFlash(
            ex,
            "/simulation",
            "All SIMULATED telemetry records cleared; REAL logs preserved.",
            false
        );
    }
}
