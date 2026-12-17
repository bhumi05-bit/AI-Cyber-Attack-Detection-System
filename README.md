# CyberGuard — AI Cyber Attack Detection System (Enterprise SOC Platform)

**CyberGuard** is a Core Java Security Operations Center (SOC) web platform built without heavy frameworks. It combines a Dark Cybersecurity SOC web interface with modular rule-based threat detection, live simulated telemetry monitoring, threat intelligence, incident investigation workflows, an attack simulation lab, CSV/PDF reporting, persistent file/MySQL storage, and multithreaded HTTP handling.

---

## 1. Project Description

CyberGuard acts as an end-to-end network security monitoring console powered by Java's built-in `com.sun.net.httpserver.HttpServer`. Security operators authenticate with session-based login (`admin` / `admin123`), ingest or stream network telemetry, correlate suspicious activity through an explainable rule-based `DetectionEngine` (`ThreatDetector`), investigate alerts in an Incident Investigation Centre, manage an IP blacklist and local Threat Intelligence database, run safe Attack Simulation Lab scenarios, and export live analytics in CSV and PDF formats.

Simulated telemetry (`SIMULATED`) and manually ingested or imported records (`REAL`) are tracked separately on every log entry so demonstration activity is never confused with real collected events.

---

## 2. Technologies Used

- **Core Java (JDK 17+ / verified on JDK 26.0.2)**
- **Embedded HTTP Server**: `com.sun.net.httpserver.HttpServer` + `Executors.newFixedThreadPool(8)`
- **Java Collections Framework**: `ArrayList`, `HashMap`, `LinkedHashMap`, `HashSet`, `TreeSet`, `ConcurrentHashMap`
- **Functional Java**: Stream API, Lambda Expressions, `Collectors` (`groupingBy`, `counting`)
- **Concurrency & Thread Safety**: `ReentrantReadWriteLock`, `AtomicInteger`, `synchronized` detection/investigation updates
- **Persistence**: Atomic file persistence (`data/*.dat`) by default + optional MySQL 8.0 JDBC (`PreparedStatement`, `sql/schema.sql`)
- **Export Utilities**: Pure Java CSV exporter + dependency-free PDF 1.4 generator (`PdfReportUtil`)
- **Frontend**: Semantic HTML5, Dark Cybersecurity SOC CSS3, Vanilla JS, and inline interactive SVG charts (no external CDN dependencies)

---

## 3. Project Architecture

CyberGuard follows an **MVC + Service + Repository** architecture:

```text
src/main/java/com/cyberguard/
├── Main.java                       # Entry point, DI wiring, 13-route HTTP dispatcher
├── model/                          # Encapsulated domain models & DTOs
│   ├── Admin.java
│   ├── LogRecord.java              # Source/dest IP, port, protocol, status, REAL/SIMULATED origin
│   ├── Alert.java                  # Alert + riskScore (0-100), recommendedAction, notes, history
│   ├── AlertStatus.java            # NEW, INVESTIGATING, CONTAINED, RESOLVED
│   ├── ThreatSeverity.java         # CRITICAL, HIGH, MEDIUM, LOW
│   ├── ThreatIntelRecord.java      # Local IP reputation & first/last-seen metadata
│   ├── SocSettings.java            # Configurable detection thresholds & stream preferences
│   ├── SimulationResult.java       # Output record from Attack Simulation Lab
│   └── ReportSummary.java          # Stream-computed analytics & TrendBucket DTO
├── util/
│   ├── ValidationUtil.java         # IPv4, port, protocol, activity, HTML & encoding helpers
│   ├── SecurityUtil.java           # SHA-256 hashing & constant-time digest checks
│   ├── FileUtil.java               # Atomic temp-file writes & buffered reads
│   ├── DatabaseUtil.java           # Optional MySQL config & health check
│   ├── PdfReportUtil.java          # Pure Java PDF 1.4 report builder
│   └── HttpUtil.java               # Form/query parsing, cookies, redirects, binary downloads
├── repository/
│   ├── LogRepository.java / AlertRepository.java / BlacklistRepository.java
│   ├── AdminRepository.java / ThreatIntelRepository.java / SettingsRepository.java
│   ├── FileRepository.java         # Thread-safe ReentrantReadWriteLock + data/*.dat storage
│   ├── JdbcRepository.java         # MySQL PreparedStatement DAO implementation
│   └── RepositoryManager.java      # Auto-selects MySQL JDBC or FileRepository
├── service/
│   ├── ThreatDetector.java         # Modular detector interface (ready for future ML plug-ins)
│   ├── DetectionEngine.java        # Explainable rule-based detector with 0-100 risk scores
│   ├── AuthService.java            # Session management via ConcurrentHashMap
│   ├── LogService.java             # Validation, CSV import/export, live stream generator
│   ├── AlertService.java           # Scan orchestration, deduplication, investigation workflow
│   ├── ThreatIntelService.java     # Local IP reputation management & alert correlation
│   ├── BlacklistService.java       # TreeSet IP blacklist + Stream hit counts
│   ├── SimulationService.java      # Runs Attack Simulation Lab scenarios through DetectionEngine
│   └── ReportService.java          # Stream API analytics, trend buckets & CSV export
├── controller/                     # HTTP request handlers per module
└── view/                           # Dark SOC views & embedded CSS/JS assets
```

---

## 4. Platform Features

1. **Overview Dashboard (`/dashboard`)**: Live KPIs (Total Network Events, Threats Detected, Critical Alerts, Suspicious IP Addresses, Resolved Incidents, Network Traffic Volume), SVG Network Traffic Trend chart, Threat Severity Donut chart, Recent Security Alerts, Top Suspicious IPs, Recent Activity Timeline, and live System Health summary.
2. **Live Network Monitoring (`/monitoring`)**: Displays incoming Source IP, Destination IP, Port, Protocol, Timestamp, Traffic Status, Suspicious Indicators, and Origin (`REAL` / `SIMULATED`) with a controlled simulated telemetry stream.
3. **Network Activity Logs (`/logs` & `/add`)**: Manual log entry, CSV upload/paste import, search by IP, filter by protocol/activity/origin, multi-column sorting, pagination (15 rows/page), and CSV export.
4. **Threat Detection Engine (`/detection`)**: Modular rule-based scanner showing configurable thresholds, 0–100 risk scores, detection reasons, and recommended defensive actions.
5. **Threat Intelligence Centre (`/threat-intel`)**: Local suspicious IP database with reputation tags, risk scores, associated alert counts, and first-seen/last-seen timestamps.
6. **Security Alerts (`/alerts`) & Attack History (`/history`)**: Filterable active alerts, bulk/individual resolution, and full historical audit view.
7. **Incident Investigation Centre (`/investigations`)**: Open any alert, inspect detection reason & recommended action, review related `LogRecord`s, change severity/status (`NEW`, `INVESTIGATING`, `CONTAINED`, `RESOLVED`), assign analyst, add notes, and view full incident activity history.
8. **IP Blacklist (`/blacklist`)**: Add/remove validated IPv4 addresses and view hit counts across stored logs.
9. **Attack Simulation Lab (`/simulation`)**: Safe predefined scenarios (`Suspicious Login Activity`, `Unusual Traffic Spike`, `Repeated Connection Attempts`, `Suspicious IP Activity`) executed directly through the real Java `DetectionEngine`.
10. **Reports & Analytics (`/reports`)**: Stream-computed summaries, severity/category/protocol breakdowns, detection history, and downloadable **CSV** & **PDF** exports.
11. **System Health Monitor (`/system`)**: Dynamic checks for HTTP Server, Detection Engine, File/MySQL storage health, processed records, last scan time, JVM heap usage, and live uptime.
12. **Settings (`/settings`)**: Tune detection thresholds, configure live telemetry stream batch size, reload `config/db.properties`, and clear simulated telemetry separately from real logs.

---

## 5. How the Threat Detection Engine Works

`DetectionEngine` implements the modular `ThreatDetector` interface (`evaluate(logs, blacklist, settings)`), allowing future machine-learning detectors to be integrated cleanly without changing callers. It is an **explainable rule-based engine** (not a trained ML model):

1. Groups `LogRecord`s by `sourceIp` using `Collectors.groupingBy(..., LinkedHashMap::new, Collectors.toList())`.
2. Tracks distinct destination ports per IP in a `HashSet<Integer>` (sorted via `TreeSet<Integer>`).
3. Evaluates six configurable rules loaded from `SocSettings`:
   - **Blacklisted IP Match** (Risk `90–100`, `CRITICAL`)
   - **Repeated Failed Logins / Brute Force** (`>= bruteForceLimit`, Risk `65–98`, `HIGH`/`CRITICAL`)
   - **Suspicious Connection Patterns / Port Scan** (`>= portScanLimit` distinct ports, Risk `68–92`, `HIGH`)
   - **Repeated Requests / Flood (DoS)** (`>= floodLimit` requests, Risk `70–95`, `HIGH`)
   - **Unusual Traffic Volume / Exfiltration** (`>= largeTransferMb` MB single transfer or 3x cumulative, Risk `62–84`, `MEDIUM`/`HIGH`)
   - **Sensitive Port Access** (ports `23, 135, 445, 3389`, Risk `52–78`, `MEDIUM`)
4. Assigns each alert a `0–100` risk score, human-readable detection reason, and recommended defensive action, while `AlertService` prevents duplicate open alerts for the same `(threatCategory, sourceIp)`.

---

## 6. How to Run the Project

### Option A: VS Code
1. Open the `CyberGuard` folder (`File -> Open Folder...`).
2. Ensure **Extension Pack for Java** is installed.
3. Open `src/main/java/com/cyberguard/Main.java` and press **F5** (uses `.vscode/launch.json`).
4. Open `http://localhost:8080` and sign in with **`Bhumi` / `hii123`** or **`Ishika` / `hey123`**.

### Option B: Windows / Linux Terminal
- Windows: `run.bat`
- Linux / macOS / Git Bash: `chmod +x run.sh && ./run.sh`

*(Optional MySQL JDBC: run `sql/schema.sql` in MySQL 8.0, place `mysql-connector-j-*.jar` in `lib/`, and set `db.enabled=true` in `config/db.properties`.)*

---

## 7. Sample Demonstration Walkthrough (For Evaluation / Viva)

1. Sign in at `http://localhost:8080/login` (`Bhumi` / `hii123` or `Ishika` / `hey123`).
2. Visit **Live Network Monitoring** (`/monitoring`) and click **Stream Simulated Events** to watch live incoming flows tagged `SIMULATED`.
3. Open **Attack Simulation Lab** (`/simulation`), run **Suspicious Login Activity** and **Unusual Traffic Spike**, and observe how the real `DetectionEngine` creates alerts with risk scores (`0–100`).
4. Open **Incident Investigation** (`/investigations`), inspect related network logs for the offending IP, change status to `INVESTIGATING`, save a note, and then mark it `RESOLVED`.
5. Open **Network Activity Logs** (`/logs`) -> **Add / Import Logs** (`/add`) and upload `sample_logs.csv` (tagged `REAL`).
6. Open **Reports & Analytics** (`/reports`) and download both the **CSV** and **PDF** reports, then check **System Health** (`/system`) to verify storage and uptime metrics.
