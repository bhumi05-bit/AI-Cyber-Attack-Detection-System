package com.cyberguard;

import com.cyberguard.controller.AlertController;
import com.cyberguard.controller.AuthController;
import com.cyberguard.controller.BlacklistController;
import com.cyberguard.controller.DashboardController;
import com.cyberguard.controller.InvestigationController;
import com.cyberguard.controller.LogController;
import com.cyberguard.controller.MonitoringController;
import com.cyberguard.controller.ReportController;
import com.cyberguard.controller.SimulationController;
import com.cyberguard.controller.SystemController;
import com.cyberguard.controller.ThreatIntelController;
import com.cyberguard.repository.RepositoryManager;
import com.cyberguard.service.AlertService;
import com.cyberguard.service.AuthService;
import com.cyberguard.service.AuthService.SessionInfo;
import com.cyberguard.service.BlacklistService;
import com.cyberguard.service.LogService;
import com.cyberguard.service.ReportService;
import com.cyberguard.service.SimulationService;
import com.cyberguard.service.ThreatIntelService;
import com.cyberguard.util.HttpUtil;
import com.cyberguard.util.ValidationUtil;
import com.cyberguard.view.Assets;
import com.cyberguard.view.LayoutView;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Executors;

/**
 * CyberGuard AI Cyber Attack Detection System - Application Entry Point.
 */
public class Main {
    private static final int DEFAULT_PORT = 8080;
    private static final int HTTP_THREADS = 8;

    private final AuthService authService;
    private final AuthController authController;
    private final DashboardController dashboardController;
    private final MonitoringController monitoringController;
    private final LogController logController;
    private final AlertController alertController;
    private final ThreatIntelController threatIntelController;
    private final InvestigationController investigationController;
    private final BlacklistController blacklistController;
    private final SimulationController simulationController;
    private final ReportController reportController;
    private final SystemController systemController;

    public Main(RepositoryManager repositoryManager) {
        this.authService = new AuthService(repositoryManager.getAdminRepository());
        LogService logService = new LogService(repositoryManager.getLogRepository());
        BlacklistService blacklistService = new BlacklistService(
            repositoryManager.getBlacklistRepository(), repositoryManager.getLogRepository());
        AlertService alertService = new AlertService(
            repositoryManager.getLogRepository(), repositoryManager.getAlertRepository(),
            repositoryManager.getBlacklistRepository(), repositoryManager.getSettingsRepository());
        ThreatIntelService intelService = new ThreatIntelService(
            repositoryManager.getThreatIntelRepository(), repositoryManager.getAlertRepository(),
            repositoryManager.getBlacklistRepository());
        SimulationService simulationService = new SimulationService(
            repositoryManager.getLogRepository(), alertService, repositoryManager.getBlacklistRepository());
        ReportService reportService = new ReportService(
            repositoryManager.getLogRepository(), repositoryManager.getAlertRepository());

        this.authController = new AuthController(authService);
        this.dashboardController = new DashboardController(logService, alertService, blacklistService, reportService, repositoryManager);
        this.monitoringController = new MonitoringController(logService, alertService, blacklistService, repositoryManager.getSettingsRepository());
        this.logController = new LogController(logService, alertService, blacklistService);
        this.alertController = new AlertController(alertService, logService, blacklistService, repositoryManager.getSettingsRepository());
        this.threatIntelController = new ThreatIntelController(intelService, alertService);
        this.investigationController = new InvestigationController(alertService, blacklistService, repositoryManager.getThreatIntelRepository());
        this.blacklistController = new BlacklistController(blacklistService, alertService);
        this.simulationController = new SimulationController(simulationService, logService, alertService);
        this.reportController = new ReportController(reportService, alertService);
        this.systemController = new SystemController(
            repositoryManager, authService, logService, alertService,
            blacklistService, repositoryManager.getSettingsRepository(), HTTP_THREADS);
    }

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? ValidationUtil.parseIntOrDefault(args[0], DEFAULT_PORT) : DEFAULT_PORT;
        RepositoryManager repoManager = new RepositoryManager();
        Main app = new Main(repoManager);

        HttpServer server;
        try {
            server = HttpServer.create(new InetSocketAddress(port), 0);
        } catch (java.net.BindException e) {
            System.err.println("============================================================");
            System.err.println(" ERROR: Port " + port + " is already in use by another running server.");
            System.err.println(" Stop the previous CyberGuard/Java process first (Ctrl+C or stop in VS Code),");
            System.err.println(" or run on another port: java -cp out com.cyberguard.Main 8081");
            System.err.println("============================================================");
            return;
        }
        server.createContext("/", app::dispatch);
        server.setExecutor(Executors.newFixedThreadPool(HTTP_THREADS));
        server.start();

        System.out.println("============================================================");
        System.out.println(" CyberGuard SOC running at http://localhost:" + port);
        System.out.println(" Storage Engine : " + repoManager.getStorageModeLabel());
        System.out.println(" Login Accounts : Bhumi / hii123  |  Ishika / hey123");
        System.out.println("============================================================");
    }

    public void dispatch(HttpExchange ex) throws IOException {
        try {
            String path = ex.getRequestURI().getPath();
            String method = ex.getRequestMethod().toUpperCase();
            Map<String, String> query = HttpUtil.parseFormOrQuery(ex.getRequestURI().getRawQuery());
            String msg = query.get("msg");
            boolean isError = "1".equals(query.get("err"));

            if ("/style.css".equals(path)) { HttpUtil.send(ex, 200, "text/css", Assets.CSS); return; }
            if ("/app.js".equals(path)) { HttpUtil.send(ex, 200, "application/javascript", Assets.JS); return; }
            if ("/login".equals(path)) { authController.handleLogin(ex); return; }
            if ("/logout".equals(path)) { authController.handleLogout(ex); return; }

            Optional<SessionInfo> session = authService.validateSession(HttpUtil.getCookie(ex, "SID"));
            if (session.isEmpty()) {
                HttpUtil.redirect(ex, "/login");
                return;
            }
            String username = session.get().username();

            if ("POST".equals(method)) {
                switch (path) {
                    case "/add" -> logController.handleAddLog(ex);
                    case "/upload" -> logController.handleCsvUpload(ex);
                    case "/clear" -> logController.handleClearLogs(ex);
                    case "/sample" -> dashboardController.handleLoadSample(ex);
                    case "/monitoring/stream" -> monitoringController.handleStreamBatch(ex);
                    case "/monitoring/toggle" -> monitoringController.handleToggleStream(ex);
                    case "/analyze" -> alertController.handleRunDetection(ex);
                    case "/resolve" -> alertController.handleResolveAlert(ex, username);
                    case "/alerts/resolve-all" -> alertController.handleResolveAll(ex, username);
                    case "/threat-intel/add" -> threatIntelController.handleSaveIntel(ex);
                    case "/threat-intel/delete" -> threatIntelController.handleDeleteIntel(ex);
                    case "/investigations/update" -> investigationController.handleUpdate(ex, username);
                    case "/investigations/quick" -> investigationController.handleQuickAction(ex, username);
                    case "/investigations/blacklist" -> investigationController.handleToggleBlacklist(ex);
                    case "/blacklist" -> blacklistController.handleAddIp(ex);
                    case "/blacklist/remove" -> blacklistController.handleRemoveIp(ex);
                    case "/simulation/run" -> simulationController.handleRunScenario(ex);
                    case "/simulation/clear-sim" -> simulationController.handleClearSimulated(ex);
                    case "/settings/save" -> systemController.handleSaveSettings(ex);
                    case "/settings/reload-db" -> systemController.handleReloadDb(ex);
                    case "/settings/clear-alerts" -> systemController.handleClearAlerts(ex);
                    default -> sendNotFound(ex, username);
                }
                return;
            }

            if ("GET".equals(method)) {
                switch (path) {
                    case "/", "/dashboard" -> dashboardController.showDashboard(ex, username, msg, isError);
                    case "/monitoring" -> monitoringController.showMonitoringPage(ex, username, msg, isError);
                    case "/logs" -> logController.showLogsPage(ex, query, username, msg, isError);
                    case "/logs/export" -> logController.exportLogsCsv(ex);
                    case "/add" -> logController.showAddPage(ex, username, msg, isError);
                    case "/detection" -> alertController.showDetectionPage(ex, username, msg, isError);
                    case "/threat-intel" -> threatIntelController.showIntelPage(ex, query, username, msg, isError);
                    case "/alerts" -> alertController.showAlertsPage(ex, query, username, msg, isError);
                    case "/investigations" -> investigationController.showInvestigationPage(ex, query, username, msg, isError);
                    case "/blacklist" -> blacklistController.showBlacklistPage(ex, username, msg, isError);
                    case "/history" -> alertController.showHistoryPage(ex, query, username, msg, isError);
                    case "/simulation" -> simulationController.showSimulationPage(ex, username, msg, isError);
                    case "/reports" -> reportController.showReportsPage(ex, username, msg, isError);
                    case "/reports/export/csv" -> reportController.exportCsvReport(ex);
                    case "/reports/export/pdf" -> reportController.exportPdfReport(ex);
                    case "/system" -> systemController.showSystemPage(ex, username, msg, isError);
                    case "/settings" -> systemController.showSettingsPage(ex, username, msg, isError);
                    default -> sendNotFound(ex, username);
                }
                return;
            }

            HttpUtil.send(ex, 405, "text/plain", "Method Not Allowed");
        } catch (Exception e) {
            System.err.println("[CyberGuard Error] " + e.getClass().getSimpleName() + ": " + e.getMessage());
            String friendly = LayoutView.render(
                "Operation Error",
                "dashboard",
                "An unexpected error occurred while processing your request. Please verify your input and try again.",
                true,
                "<div class='card'><p class='card-sub'>The operation could not be completed safely. Return to the <a href='/dashboard'>Overview Dashboard</a>.</p></div>",
                "admin",
                0,
                0
            );
            HttpUtil.send(ex, 500, "text/html", friendly);
        }
    }

    private void sendNotFound(HttpExchange ex, String username) throws IOException {
        String body = "<div class='card'><h3>Page Not Found (404)</h3><p class='card-sub'>The requested SOC route does not exist. <a href='/dashboard'>Return to Overview Dashboard</a>.</p></div>";
        String html = LayoutView.render("Not Found", "dashboard", null, false, body, username, 0, 0);
        HttpUtil.send(ex, 404, "text/html", html);
    }
}
