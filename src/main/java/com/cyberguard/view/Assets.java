package com.cyberguard.view;

/**
 * Dark Navy (#080E1D) & Bright Cyan (#16CBEA) Enterprise SOC Design System.
 */
public final class Assets {
    private Assets() {
    }

    public static final String CSS = """
        :root {
            --bg: #080E1D;
            --bg-sidebar: #0B1224;
            --surface: #0F182F;
            --surface-2: #14203D;
            --surface-hover: #18274A;
            --border: rgba(148, 163, 184, 0.16);
            --border-cyan: rgba(22, 203, 234, 0.34);
            --text: #FFFFFF;
            --text-body: #E2E8F0;
            --muted: #94A3B8;
            --dim: #64748B;
            --cyan: #16CBEA;
            --teal: #14B8A6;
            --blue: #2563EB;
            --crit: #EF4444;
            --crit-soft: rgba(239, 68, 68, 0.15);
            --high: #F97316;
            --high-soft: rgba(249, 115, 22, 0.15);
            --warn: #F59E0B;
            --warn-soft: rgba(245, 158, 11, 0.15);
            --ok: #10B981;
            --ok-soft: rgba(16, 185, 129, 0.15);
            --shadow-sm: 0 4px 16px rgba(2, 6, 23, 0.32);
            --shadow-md: 0 12px 32px rgba(2, 6, 23, 0.45);
            --radius: 13px;
            --mono: 'Cascadia Code', 'Consolas', 'Courier New', monospace;
            --bg-shell:
                radial-gradient(circle at 15% 10%, rgba(22, 203, 234, 0.08), transparent 36%),
                radial-gradient(circle at 85% 15%, rgba(37, 99, 235, 0.09), transparent 36%),
                #080E1D;
            --bg-sidebar-grad: linear-gradient(180deg, #0B1224 0%, #091020 100%);
            --bg-topnav: rgba(11, 18, 36, 0.88);
            --bg-card-grad: linear-gradient(160deg, rgba(15, 24, 47, 0.96) 0%, rgba(19, 31, 61, 0.92) 100%);
            --bg-kpi-grad: linear-gradient(145deg, #0F1932 0%, #132142 100%);
            --bg-dropdown: #0D162B;
            --bg-inset: #080E1D;
            --bg-login:
                radial-gradient(circle at 20% 20%, rgba(22, 203, 234, 0.14), transparent 40%),
                radial-gradient(circle at 80% 80%, rgba(37, 99, 235, 0.16), transparent 42%),
                #080E1D;
            --accent-soft: rgba(22, 203, 234, 0.12);
            --link-hover: #67E8F9;
            --crit-fg: #FCA5A5;
            --high-fg: #FDBA74;
            --warn-fg: #FCD34D;
            --ok-fg: #6EE7B7;
            --sim-fg: #93C5FD;
            --msg-ok-fg: #A7F3D0;
            --msg-bad-fg: #FECACA;
            --sage-bg: rgba(20, 184, 166, 0.16);
            --sage-fg: #5EEAD4;
            --sage-border: rgba(20, 184, 166, 0.38);
            --primary-btn: linear-gradient(135deg, #0EA5E9 0%, #16CBEA 100%);
            --primary-btn-fg: #06101F;
            --primary-btn-shadow: 0 4px 14px rgba(22, 203, 234, 0.22);
        }

        html[data-theme="light"] {
            --bg: #F3F6FB;
            --bg-sidebar: #FFFFFF;
            --surface: #FFFFFF;
            --surface-2: #EEF3F9;
            --surface-hover: #E5EDF7;
            --border: rgba(15, 23, 42, 0.12);
            --border-cyan: rgba(2, 132, 199, 0.34);
            --text: #0F172A;
            --text-body: #334155;
            --muted: #64748B;
            --dim: #94A3B8;
            --cyan: #0284C7;
            --teal: #0D9488;
            --blue: #2563EB;
            --crit: #DC2626;
            --crit-soft: rgba(220, 38, 38, 0.10);
            --high: #EA580C;
            --high-soft: rgba(234, 88, 12, 0.11);
            --warn: #D97706;
            --warn-soft: rgba(217, 119, 6, 0.12);
            --ok: #059669;
            --ok-soft: rgba(5, 150, 105, 0.11);
            --shadow-sm: 0 2px 10px rgba(15, 23, 42, 0.06);
            --shadow-md: 0 12px 28px rgba(15, 23, 42, 0.10);
            --bg-shell:
                radial-gradient(circle at 15% 10%, rgba(2, 132, 199, 0.06), transparent 36%),
                radial-gradient(circle at 85% 15%, rgba(37, 99, 235, 0.06), transparent 36%),
                #F3F6FB;
            --bg-sidebar-grad: linear-gradient(180deg, #FFFFFF 0%, #F8FAFC 100%);
            --bg-topnav: rgba(255, 255, 255, 0.92);
            --bg-card-grad: #FFFFFF;
            --bg-kpi-grad: #FFFFFF;
            --bg-dropdown: #FFFFFF;
            --bg-inset: #F8FAFC;
            --bg-login:
                radial-gradient(circle at 20% 20%, rgba(2, 132, 199, 0.10), transparent 42%),
                radial-gradient(circle at 80% 80%, rgba(37, 99, 235, 0.10), transparent 44%),
                #F3F6FB;
            --accent-soft: rgba(2, 132, 199, 0.10);
            --link-hover: #0369A1;
            --crit-fg: #B91C1C;
            --high-fg: #C2410C;
            --warn-fg: #B45309;
            --ok-fg: #047857;
            --sim-fg: #1D4ED8;
            --msg-ok-fg: #065F46;
            --msg-bad-fg: #991B1B;
            --sage-bg: rgba(13, 148, 136, 0.10);
            --sage-fg: #0F766E;
            --sage-border: rgba(13, 148, 136, 0.34);
            --primary-btn: linear-gradient(135deg, #0284C7 0%, #0EA5E9 100%);
            --primary-btn-fg: #FFFFFF;
            --primary-btn-shadow: 0 4px 12px rgba(2, 132, 199, 0.22);
        }

        * { box-sizing: border-box; }
        html, body {
            margin: 0;
            padding: 0;
            min-height: 100vh;
            background: var(--bg);
            color: var(--text-body);
            font-family: 'Inter', 'Segoe UI', system-ui, -apple-system, sans-serif;
            line-height: 1.55;
            -webkit-font-smoothing: antialiased;
            font-variant-numeric: tabular-nums;
        }
        body.app-shell {
            display: flex;
            background: var(--bg-shell);
            transition: background-color 0.2s ease, color 0.2s ease;
        }
        a { color: var(--cyan); text-decoration: none; transition: color 0.15s ease; }
        a:hover { color: var(--link-hover); }

        /* Fixed Left Sidebar */
        aside.sidebar {
            width: 268px;
            flex-shrink: 0;
            background: var(--bg-sidebar-grad);
            border-right: 1px solid var(--border);
            padding: 18px 12px;
            position: sticky;
            top: 0;
            height: 100vh;
            overflow-y: auto;
            overflow-x: hidden;
            display: flex;
            flex-direction: column;
            justify-content: space-between;
            z-index: 40;
            transition: width 0.22s ease, transform 0.24s ease;
        }
        .sb-top { display: flex; flex-direction: column; gap: 4px; }
        .brand-row {
            display: flex;
            align-items: center;
            justify-content: space-between;
            gap: 10px;
            padding: 4px 6px 15px;
            margin-bottom: 6px;
            border-bottom: 1px solid var(--border);
        }
        .brand-left { display: flex; align-items: center; gap: 11px; min-width: 0; }
        .brand-logo {
            width: 38px;
            height: 38px;
            border-radius: 10px;
            background: linear-gradient(135deg, rgba(22, 203, 234, 0.22), rgba(37, 99, 235, 0.26));
            border: 1px solid var(--border-cyan);
            color: var(--cyan);
            display: flex;
            align-items: center;
            justify-content: center;
            flex-shrink: 0;
        }
        .brand-text h1 { margin: 0; font-size: 17px; font-weight: 700; color: var(--text); white-space: nowrap; }
        .brand-text p { margin: 1px 0 0; font-size: 11px; color: var(--muted); white-space: nowrap; }
        .collapse-btn {
            width: 28px;
            height: 28px;
            border-radius: 7px;
            border: 1px solid var(--border);
            background: var(--surface);
            color: var(--muted);
            display: inline-flex;
            align-items: center;
            justify-content: center;
            cursor: pointer;
            margin: 0;
            padding: 0;
            flex-shrink: 0;
            box-shadow: none;
        }
        .collapse-btn:hover { background: var(--surface-hover); color: var(--cyan); border-color: var(--border-cyan); transform: none; box-shadow: none; }

        .nav-label {
            font-size: 10px;
            font-weight: 700;
            text-transform: uppercase;
            letter-spacing: 0.9px;
            color: var(--dim);
            padding: 12px 10px 4px;
            white-space: nowrap;
        }
        .nav-group { display: flex; flex-direction: column; gap: 2px; }
        aside a.nav-item {
            display: flex;
            align-items: center;
            justify-content: space-between;
            padding: 8.5px 11px;
            border-radius: 9px;
            color: var(--muted);
            font-size: 13px;
            font-weight: 500;
            border: 1px solid transparent;
            transition: all 0.16s ease;
            white-space: nowrap;
        }
        aside a.nav-item .nl { display: flex; align-items: center; gap: 10px; min-width: 0; }
        aside a.nav-item svg { width: 16px; height: 16px; flex-shrink: 0; stroke-width: 1.9; }
        aside a.nav-item:hover { background: var(--accent-soft); color: var(--text); border-color: var(--border-cyan); }
        aside a.nav-item.on {
            background: linear-gradient(90deg, rgba(22, 203, 234, 0.18), rgba(37, 99, 235, 0.14));
            color: var(--text);
            border-color: var(--border-cyan);
            font-weight: 600;
        }
        aside a.nav-item.on svg { color: var(--cyan); }
        .nav-pill {
            font-size: 10.5px;
            font-weight: 700;
            padding: 1px 7px;
            border-radius: 999px;
            background: var(--surface-2);
            color: var(--muted);
            border: 1px solid var(--border);
        }
        .nav-pill.warn { background: var(--crit-soft); color: var(--crit-fg); border-color: rgba(239, 68, 68, 0.35); }

        .side-foot {
            margin-top: 16px;
            padding-top: 14px;
            border-top: 1px solid var(--border);
            display: flex;
            flex-direction: column;
            gap: 9px;
        }
        .admin-card {
            display: flex;
            align-items: center;
            gap: 10px;
            padding: 9px 10px;
            border-radius: 10px;
            background: var(--surface);
            border: 1px solid var(--border);
        }
        .admin-avatar {
            width: 32px;
            height: 32px;
            border-radius: 50%;
            background: linear-gradient(135deg, var(--cyan), var(--blue));
            color: #06101F;
            font-weight: 800;
            font-size: 12px;
            display: flex;
            align-items: center;
            justify-content: center;
            flex-shrink: 0;
        }
        .admin-meta { min-width: 0; }
        .admin-name { font-size: 12.5px; font-weight: 600; color: var(--text); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
        .admin-role { font-size: 11px; color: var(--muted); display: flex; align-items: center; gap: 5px; white-space: nowrap; }
        .status-dot { width: 7px; height: 7px; border-radius: 50%; background: var(--ok); display: inline-block; flex-shrink: 0; }
        .status-dot.crit { background: var(--crit); }
        .status-dot.warn { background: var(--warn); }

        aside a.out-btn {
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
            padding: 8px 12px;
            border-radius: 9px;
            color: var(--crit-fg);
            background: var(--crit-soft);
            border: 1px solid rgba(239, 68, 68, 0.28);
            font-size: 12.5px;
            font-weight: 600;
            white-space: nowrap;
        }
        aside a.out-btn:hover { background: rgba(239, 68, 68, 0.24); color: var(--crit-fg); }

        body.sb-collapsed aside.sidebar { width: 76px; padding: 18px 9px; }
        body.sb-collapsed .brand-text,
        body.sb-collapsed .nav-label,
        body.sb-collapsed .nav-text,
        body.sb-collapsed .nav-pill,
        body.sb-collapsed .admin-meta,
        body.sb-collapsed .out-text { display: none; }
        body.sb-collapsed .brand-row { justify-content: center; flex-direction: column; gap: 10px; }
        body.sb-collapsed aside a.nav-item { justify-content: center; padding: 10px; }
        body.sb-collapsed .admin-card { justify-content: center; padding: 7px; }
        body.sb-collapsed aside a.out-btn { padding: 9px; }

        /* Top Navigation Bar */
        .app-main { flex: 1; min-width: 0; display: flex; flex-direction: column; }
        header.top-nav {
            background: var(--bg-topnav);
            backdrop-filter: blur(14px);
            border-bottom: 1px solid var(--border);
            padding: 13px 34px;
            display: flex;
            align-items: center;
            justify-content: space-between;
            flex-wrap: wrap;
            gap: 14px;
            position: sticky;
            top: 0;
            z-index: 30;
        }
        .top-left { display: flex; align-items: center; gap: 14px; min-width: 0; }
        .mobile-menu-btn {
            display: none;
            background: var(--surface);
            border: 1px solid var(--border);
            color: var(--text);
            padding: 7px 10px;
            border-radius: 8px;
            cursor: pointer;
            margin: 0;
        }
        .breadcrumbs { display: flex; align-items: center; gap: 7px; font-size: 13px; color: var(--muted); flex-wrap: wrap; }
        .breadcrumbs strong { color: var(--text); font-weight: 600; }
        .top-right { display: flex; align-items: center; gap: 12px; flex-wrap: wrap; }

        .top-search { position: relative; width: 225px; }
        .top-search input {
            width: 100%;
            padding: 7px 12px 7px 34px;
            font-size: 12.5px;
            border-radius: 999px;
            border: 1px solid var(--border);
            background: var(--bg-inset);
            color: var(--text);
        }
        .top-search input:focus { border-color: var(--cyan); box-shadow: 0 0 0 3px var(--accent-soft); }
        .top-search svg { position: absolute; left: 11px; top: 50%; transform: translateY(-50%); width: 14px; height: 14px; color: var(--muted); pointer-events: none; }

        .date-chip {
            display: inline-flex;
            align-items: center;
            gap: 7px;
            padding: 6px 12px;
            border-radius: 999px;
            background: var(--surface);
            border: 1px solid var(--border);
            font-size: 12px;
            font-weight: 600;
            color: var(--text-body);
            white-space: nowrap;
        }
        .theme-btn {
            display: inline-flex;
            align-items: center;
            gap: 6px;
            height: 35px;
            padding: 0 12px;
            border-radius: 9px;
            background: var(--surface);
            border: 1px solid var(--border);
            color: var(--text);
            font-size: 12px;
            font-weight: 600;
            cursor: pointer;
            margin: 0;
            box-shadow: none;
            transition: border-color 0.16s ease, color 0.16s ease, background 0.16s ease;
        }
        .theme-btn:hover {
            background: var(--surface-hover);
            border-color: var(--border-cyan);
            color: var(--cyan);
            filter: none;
            transform: none;
            box-shadow: none;
        }
        .login-theme-btn {
            position: fixed;
            top: 20px;
            right: 24px;
            z-index: 50;
            box-shadow: var(--shadow-sm);
        }
        .notif-btn {
            position: relative;
            display: inline-flex;
            align-items: center;
            justify-content: center;
            width: 35px;
            height: 35px;
            border-radius: 9px;
            background: var(--surface);
            border: 1px solid var(--border);
            color: var(--text);
        }
        .notif-btn:hover { border-color: var(--border-cyan); color: var(--cyan); }
        .notif-count {
            position: absolute;
            top: -5px; right: -5px;
            min-width: 18px; height: 18px;
            padding: 0 5px;
            border-radius: 999px;
            background: var(--crit);
            color: #FFFFFF;
            font-size: 10.5px; font-weight: 700;
            display: flex; align-items: center; justify-content: center;
        }
        .profile-menu { position: relative; }
        .profile-trigger {
            display: inline-flex;
            align-items: center;
            gap: 8px;
            padding: 4px 10px 4px 5px;
            border-radius: 999px;
            background: var(--surface);
            border: 1px solid var(--border);
            color: var(--text);
            font-size: 12.5px;
            font-weight: 600;
            cursor: pointer;
            margin: 0;
            box-shadow: none;
        }
        .profile-trigger:hover { background: var(--surface-hover); border-color: var(--border-cyan); color: var(--text); filter: none; transform: none; box-shadow: none; }
        .profile-dropdown {
            display: none;
            position: absolute;
            right: 0;
            top: calc(100% + 8px);
            min-width: 215px;
            background: var(--bg-dropdown);
            border: 1px solid var(--border-cyan);
            border-radius: 11px;
            box-shadow: var(--shadow-md);
            padding: 6px;
            z-index: 60;
        }
        .profile-dropdown.open { display: block; }
        .profile-dropdown a { display: block; padding: 8px 11px; border-radius: 7px; font-size: 13px; color: var(--text-body); }
        .profile-dropdown a:hover { background: var(--accent-soft); color: var(--cyan); }
        .profile-dropdown a.danger-link { color: var(--crit-fg); }
        .profile-dropdown hr { border: 0; border-top: 1px solid var(--border); margin: 6px 0; }

        main.workspace {
            flex: 1;
            padding: 28px 34px 54px;
            max-width: 1480px;
            width: 100%;
            min-width: 0;
        }
        .page-header {
            display: flex;
            align-items: flex-end;
            justify-content: space-between;
            flex-wrap: wrap;
            gap: 16px;
            margin-bottom: 24px;
        }
        .page-header h2 { margin: 0; font-size: 26px; font-weight: 700; letter-spacing: -0.35px; color: var(--text); }
        .page-header p { margin: 4px 0 0; font-size: 13.5px; color: var(--muted); }
        .header-actions { display: flex; flex-wrap: wrap; gap: 10px; align-items: center; }

        /* Cards & Grids */
        .surface-card {
            background: var(--bg-card-grad);
            border: 1px solid var(--border);
            border-radius: var(--radius);
            padding: 22px 24px;
            margin-bottom: 22px;
            box-shadow: var(--shadow-sm);
            transition: border-color 0.18s ease, transform 0.18s ease;
            overflow-x: auto;
        }
        .surface-card:hover { border-color: var(--border-cyan); }
        .card-head {
            display: flex;
            align-items: flex-start;
            justify-content: space-between;
            gap: 12px;
            margin-bottom: 16px;
            flex-wrap: wrap;
        }
        .card-head h3 { margin: 0; font-size: 16px; font-weight: 700; color: var(--text); }
        .card-sub { margin: 3px 0 0; font-size: 12.5px; color: var(--muted); }

        .kpi-grid-7 {
            display: grid;
            grid-template-columns: repeat(4, minmax(0, 1fr));
            gap: 18px;
            margin-bottom: 24px;
        }
        .kpi-card {
            background: var(--bg-kpi-grad);
            border: 1px solid var(--border);
            border-radius: var(--radius);
            padding: 20px 22px;
            box-shadow: var(--shadow-sm);
            display: flex;
            flex-direction: column;
            gap: 10px;
            position: relative;
            overflow: hidden;
            transition: transform 0.16s ease, border-color 0.16s ease;
        }
        .kpi-card::after {
            content: '';
            position: absolute;
            top: 0; left: 0; right: 0;
            height: 2px;
            background: linear-gradient(90deg, var(--cyan), var(--blue));
        }
        .kpi-card.crit-top::after { background: linear-gradient(90deg, #EF4444, #F97316); }
        .kpi-card.ok-top::after { background: linear-gradient(90deg, #10B981, #16CBEA); }
        .kpi-card:hover { transform: translateY(-2px); border-color: var(--border-cyan); }
        .kpi-top { display: flex; align-items: center; justify-content: space-between; gap: 10px; }
        .kpi-label { font-size: 12px; font-weight: 600; color: var(--muted); text-transform: uppercase; letter-spacing: 0.45px; }
        .kpi-icon {
            width: 36px; height: 36px; border-radius: 9px;
            background: var(--accent-soft);
            border: 1px solid var(--border-cyan);
            color: var(--cyan);
            display: flex; align-items: center; justify-content: center;
        }
        .kpi-icon.red { background: var(--crit-soft); border-color: rgba(239, 68, 68, 0.3); color: var(--crit-fg); }
        .kpi-icon.amber { background: var(--warn-soft); border-color: rgba(245, 158, 11, 0.3); color: var(--warn-fg); }
        .kpi-icon.green { background: var(--ok-soft); border-color: rgba(16, 185, 129, 0.3); color: var(--ok-fg); }
        .kpi-value { font-size: 28px; font-weight: 700; color: var(--text); line-height: 1.1; }
        .kpi-desc { font-size: 12px; color: var(--muted); }

        .metric-strip {
            background: var(--bg-kpi-grad);
            border: 1px solid var(--border);
            border-radius: var(--radius);
            box-shadow: var(--shadow-sm);
            display: grid;
            grid-template-columns: repeat(4, minmax(0, 1fr));
            margin-bottom: 24px;
            overflow: hidden;
        }
        .metric-cell { padding: 20px 22px; border-right: 1px solid var(--border); display: flex; flex-direction: column; gap: 5px; }
        .metric-cell:last-child { border-right: 0; }
        .metric-kicker { font-size: 11.5px; font-weight: 600; color: var(--muted); text-transform: uppercase; letter-spacing: 0.45px; }
        .metric-num { font-size: 28px; font-weight: 700; color: var(--text); }
        .metric-num.crit { color: var(--crit-fg); }
        .metric-num.ok { color: var(--cyan); }
        .metric-foot { font-size: 12px; color: var(--muted); }

        .split-70-30 { display: grid; grid-template-columns: 1.85fr 1fr; gap: 22px; margin-bottom: 24px; }
        .split-60-40 { display: grid; grid-template-columns: 1.45fr 1fr; gap: 22px; margin-bottom: 24px; }
        .split-35-65 { display: grid; grid-template-columns: 1fr 1.85fr; gap: 22px; margin-bottom: 24px; }
        .split-50-50 { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 22px; margin-bottom: 24px; }
        .split-3 { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 18px; margin-bottom: 24px; }
        .split-70-30 > *, .split-60-40 > *, .split-35-65 > *, .split-50-50 > *, .split-3 > * { min-width: 0; margin-bottom: 0; }
        .split-70-30 .surface-card, .split-60-40 .surface-card, .split-35-65 .surface-card, .split-50-50 .surface-card, .split-3 .surface-card { margin-bottom: 0; }

        .mini-stat {
            background: var(--surface);
            border: 1px solid var(--border);
            border-radius: var(--radius);
            padding: 18px 20px;
        }
        .mini-stat .label { font-size: 11.5px; font-weight: 700; color: var(--muted); text-transform: uppercase; letter-spacing: 0.5px; }
        .mini-stat .val { font-size: 24px; font-weight: 700; color: var(--text); margin: 6px 0 3px; }
        .mini-stat .sub { font-size: 12px; color: var(--muted); }

        /* Buttons & Forms */
        label { display: block; font-size: 12.5px; font-weight: 600; color: var(--muted); margin: 13px 0 6px; }
        input, select, textarea {
            width: 100%;
            padding: 10px 13px;
            border: 1px solid var(--border);
            border-radius: 9px;
            font: inherit;
            font-size: 13.5px;
            background: var(--bg-inset);
            color: var(--text);
            transition: border-color 0.15s ease, box-shadow 0.15s ease;
        }
        input:focus, select:focus, textarea:focus {
            outline: none;
            border-color: var(--cyan);
            box-shadow: 0 0 0 3px var(--accent-soft);
        }
        .field-hint { font-size: 12px; color: var(--dim); margin-top: 4px; }

        button, .btn {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
            background: var(--primary-btn);
            color: var(--primary-btn-fg);
            border: 1px solid var(--border-cyan);
            padding: 9px 18px;
            border-radius: 9px;
            font: inherit;
            font-size: 13.5px;
            font-weight: 700;
            cursor: pointer;
            margin-top: 15px;
            box-shadow: var(--primary-btn-shadow);
            transition: transform 0.14s ease, filter 0.15s ease;
        }
        button:hover, .btn:hover { filter: brightness(1.08); color: var(--primary-btn-fg); transform: translateY(-1px); }
        button.ghost, .btn.ghost { background: var(--surface-2); color: var(--text); border-color: var(--border); box-shadow: none; }
        button.ghost:hover, .btn.ghost:hover { border-color: var(--border-cyan); color: var(--cyan); }
        button.sage, .btn.sage { background: var(--sage-bg); color: var(--sage-fg); border-color: var(--sage-border); box-shadow: none; }
        button.sage:hover, .btn.sage:hover { background: var(--teal); color: #FFFFFF; }
        button.danger, .btn.danger { background: var(--crit-soft); color: var(--crit-fg); border-color: rgba(239, 68, 68, 0.38); box-shadow: none; }
        button.danger:hover, .btn.danger:hover { background: var(--crit); color: #FFFFFF; }
        button.ok, .btn.ok { background: var(--ok-soft); color: var(--ok-fg); border-color: rgba(16, 185, 129, 0.38); box-shadow: none; }
        button.ok:hover, .btn.ok:hover { background: var(--ok); color: #FFFFFF; }
        button.sm, .btn.sm { margin-top: 0; padding: 6px 12px; font-size: 12px; border-radius: 7px; }
        .action-row { display: flex; flex-wrap: wrap; align-items: center; gap: 10px; margin-bottom: 20px; }
        .action-row form { margin: 0; }
        .action-row button, .action-row .btn { margin-top: 0; }
        .btn-loading { opacity: 0.7; pointer-events: none; }

        /* Filter Bar & Pagination */
        .filter-bar {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
            gap: 12px;
            align-items: end;
            padding: 14px;
            background: var(--bg-inset);
            border: 1px solid var(--border);
            border-radius: 10px;
            margin-bottom: 16px;
        }
        .filter-bar label { margin-top: 0; font-size: 11.5px; }
        .filter-actions { display: flex; gap: 8px; align-items: center; }
        .filter-actions button, .filter-actions .btn { margin-top: 0; }
        .pagination {
            display: flex;
            align-items: center;
            justify-content: space-between;
            flex-wrap: wrap;
            gap: 12px;
            margin-top: 16px;
            padding-top: 14px;
            border-top: 1px solid var(--border);
            font-size: 12.5px;
            color: var(--muted);
        }
        .page-btns { display: flex; gap: 6px; align-items: center; }
        .page-num {
            display: inline-flex; align-items: center; justify-content: center;
            min-width: 32px; height: 32px; padding: 0 9px; border-radius: 7px;
            border: 1px solid var(--border); background: var(--bg-inset); color: var(--text);
            font-weight: 600; font-size: 12.5px;
        }
        .page-num.active { background: var(--cyan); color: var(--primary-btn-fg); border-color: var(--cyan); }
        .page-num:hover:not(.active) { border-color: var(--border-cyan); }

        /* Tables */
        table { width: 100%; border-collapse: separate; border-spacing: 0; font-size: 13px; }
        th {
            text-align: left;
            color: var(--cyan);
            font-weight: 700;
            font-size: 11px;
            text-transform: uppercase;
            letter-spacing: 0.55px;
            background: var(--bg-inset);
            border-bottom: 1px solid var(--border);
            padding: 11px 12px;
            white-space: nowrap;
        }
        td { padding: 12px; border-bottom: 1px solid var(--border); vertical-align: middle; color: var(--text-body); }
        tbody tr:hover td { background: var(--accent-soft); }
        .mono { font-family: var(--mono); font-size: 12px; }

        /* Badges, Chips & Banners */
        .msg {
            background: var(--ok-soft);
            border: 1px solid rgba(16, 185, 129, 0.38);
            color: var(--msg-ok-fg);
            padding: 12px 16px;
            border-radius: 10px;
            margin-bottom: 20px;
            font-size: 13px;
            font-weight: 500;
        }
        .msg.bad { background: var(--crit-soft); border-color: rgba(239, 68, 68, 0.42); color: var(--msg-bad-fg); }
        .b {
            display: inline-flex; align-items: center; gap: 5px;
            padding: 3px 9px; border-radius: 999px;
            font-size: 10.5px; font-weight: 700; letter-spacing: 0.4px;
            text-transform: uppercase; border: 1px solid transparent; white-space: nowrap;
        }
        .CRITICAL, .MALICIOUS, .BLOCKED, .NEW, .OPEN { background: var(--crit-soft); color: var(--crit-fg); border-color: rgba(239, 68, 68, 0.42); }
        .HIGH, .SUSPICIOUS, .FLAGGED { background: var(--high-soft); color: var(--high-fg); border-color: rgba(249, 115, 22, 0.42); }
        .MEDIUM, .MONITORED, .INVESTIGATING { background: var(--warn-soft); color: var(--warn-fg); border-color: rgba(245, 158, 11, 0.42); }
        .LOW, .RESOLVED, .ALLOW, .CLEAN { background: var(--ok-soft); color: var(--ok-fg); border-color: rgba(16, 185, 129, 0.38); }
        .CONTAINED, .SIMULATED { background: rgba(37, 99, 235, 0.14); color: var(--sim-fg); border-color: rgba(59, 130, 246, 0.38); }
        .REAL { background: var(--accent-soft); color: var(--cyan); border-color: var(--border-cyan); }

        .risk-pill {
            display: inline-flex; align-items: center; padding: 3px 8px; border-radius: 6px;
            font-family: var(--mono); font-size: 11.5px; font-weight: 700;
            background: var(--bg-inset); border: 1px solid var(--border-cyan); color: var(--cyan);
        }
        code {
            font-family: var(--mono); font-size: 12px;
            background: var(--bg-inset); border: 1px solid var(--border);
            padding: 2px 6px; border-radius: 5px; color: var(--cyan);
        }
        .chip {
            display: inline-flex; align-items: center;
            background: var(--crit-soft); color: var(--crit-fg);
            border: 1px solid rgba(239, 68, 68, 0.35);
            padding: 4px 10px; border-radius: 999px;
            font-size: 12px; font-family: var(--mono); margin: 0 6px 6px 0;
        }

        /* Visuals, Charts & Timelines */
        .empty-state { text-align: center; padding: 34px 18px; color: var(--muted); }
        .empty-state svg { width: 46px; height: 46px; color: var(--cyan); margin-bottom: 10px; }
        .empty-state h4 { margin: 0 0 6px; font-size: 15px; color: var(--text); }
        .empty-state p { margin: 0 auto 14px; max-width: 380px; font-size: 12.5px; color: var(--muted); }

        .chart-wrap { display: flex; align-items: center; gap: 22px; flex-wrap: wrap; }
        .donut-box { position: relative; width: 168px; height: 168px; flex-shrink: 0; }
        .donut-center { position: absolute; inset: 0; display: flex; flex-direction: column; align-items: center; justify-content: center; pointer-events: none; }
        .donut-center b { font-size: 26px; color: var(--text); line-height: 1.1; }
        .donut-center span { font-size: 10.5px; font-weight: 700; color: var(--muted); text-transform: uppercase; letter-spacing: 0.6px; }
        .legend { flex: 1; min-width: 170px; display: flex; flex-direction: column; gap: 8px; }
        .legend-row { display: flex; align-items: center; justify-content: space-between; font-size: 13px; padding: 6px 10px; border-radius: 8px; background: var(--bg-inset); border: 1px solid var(--border); }
        .legend-left { display: flex; align-items: center; gap: 8px; font-weight: 600; color: var(--text); }
        .dot { width: 10px; height: 10px; border-radius: 3px; display: inline-block; }

        .bar-list { display: flex; flex-direction: column; gap: 12px; }
        .bar-item-head { display: flex; justify-content: space-between; font-size: 12.5px; font-weight: 600; color: var(--text); margin-bottom: 5px; }
        .bar-track { width: 100%; height: 9px; background: rgba(148, 163, 184, 0.22); border-radius: 999px; overflow: hidden; }
        .bar-fill { height: 100%; border-radius: 999px; background: linear-gradient(90deg, var(--blue), var(--cyan)); transition: width 0.3s ease; }

        .svg-tip {
            position: fixed; z-index: 999; pointer-events: none;
            background: #060B17; color: #FFFFFF; border: 1px solid var(--border-cyan);
            padding: 6px 11px; border-radius: 7px; font-size: 12px; font-weight: 600;
            box-shadow: var(--shadow-md); display: none;
        }

        .timeline { list-style: none; padding: 0; margin: 0; display: flex; flex-direction: column; gap: 11px; }
        .timeline li {
            padding: 12px 14px 12px 16px;
            border-left: 3px solid var(--cyan);
            background: var(--bg-inset);
            border-radius: 0 9px 9px 0;
            font-size: 13px;
        }
        .timeline li.crit-line { border-left-color: var(--crit); }
        .timeline li.warn-line { border-left-color: var(--warn); }

        .rule-list { list-style: none; padding: 0; margin: 0; display: flex; flex-direction: column; gap: 10px; }
        .rule-list li {
            padding: 13px 16px; border-radius: 10px;
            background: var(--bg-inset); border: 1px solid var(--border);
            display: flex; justify-content: space-between; align-items: center; gap: 12px;
        }

        /* Split Login Screen */
        body.login-page {
            display: grid;
            grid-template-columns: 1.05fr 1fr;
            min-height: 100vh;
            background: var(--bg-login);
        }
        .login-brand-pane {
            padding: 56px;
            display: flex;
            flex-direction: column;
            justify-content: space-between;
            border-right: 1px solid var(--border);
        }
        .login-brand-pane h1 { font-size: 34px; margin: 22px 0 12px; color: var(--text); letter-spacing: -0.5px; }
        .login-brand-pane p { font-size: 15px; color: var(--muted); max-width: 450px; line-height: 1.65; }
        .login-features { list-style: none; padding: 0; margin: 28px 0 0; display: flex; flex-direction: column; gap: 12px; color: var(--text-body); font-size: 14px; }
        .login-form-pane { display: flex; align-items: center; justify-content: center; padding: 36px; }
        .login-card {
            width: 100%; max-width: 425px;
            background: var(--surface); border: 1px solid var(--border-cyan);
            border-radius: 16px; padding: 36px 32px; box-shadow: var(--shadow-md);
        }
        .login-card h2 { margin: 0; font-size: 23px; font-weight: 700; color: var(--text); }
        .login-card .sub { margin: 5px 0 22px; font-size: 13.5px; color: var(--muted); }
        .pw-wrap { position: relative; }
        .pw-wrap input { padding-right: 44px; }
        .pw-toggle {
            position: absolute; right: 8px; top: 50%; transform: translateY(-50%);
            background: transparent; border: none; color: var(--muted);
            padding: 5px; margin: 0; box-shadow: none;
        }
        .pw-toggle:hover { background: var(--surface-2); color: var(--cyan); transform: translateY(-50%); box-shadow: none; }
        .login-btn { width: 100%; margin-top: 20px; padding: 11px; font-size: 14px; }
        .login-hint {
            margin-top: 18px; padding: 11px 13px; border-radius: 9px;
            background: var(--bg-inset); border: 1px solid var(--border);
            font-size: 12.5px; color: var(--muted); text-align: center;
        }

        @media (max-width: 1200px) {
            .kpi-grid-7 { grid-template-columns: repeat(2, minmax(0, 1fr)); }
            .metric-strip { grid-template-columns: repeat(2, minmax(0, 1fr)); }
            .metric-cell { border-bottom: 1px solid var(--border); }
            .split-70-30, .split-60-40, .split-35-65, .split-50-50, .split-3 { grid-template-columns: 1fr; }
        }
        @media (max-width: 860px) {
            aside.sidebar { position: fixed; left: 0; top: 0; transform: translateX(-100%); width: 268px !important; }
            aside.sidebar.open { transform: translateX(0); box-shadow: var(--shadow-md); }
            .mobile-menu-btn { display: inline-flex; }
            .collapse-btn { display: none; }
            header.top-nav { padding: 12px 18px; }
            .top-search { width: 165px; }
            main.workspace { padding: 20px 18px 42px; }
            .kpi-grid-7 { grid-template-columns: 1fr; }
            body.login-page { grid-template-columns: 1fr; }
            .login-brand-pane { display: none; }
        }
    """;

    public static final String JS = """
        (function() {
            const savedTheme = localStorage.getItem('cyberguard_theme');
            if (savedTheme === 'light' || savedTheme === 'dark') {
                document.documentElement.setAttribute('data-theme', savedTheme);
            }
            const saved = localStorage.getItem('cyberguard_sb_collapsed');
            if (saved === '1' && window.innerWidth > 860 && document.body) {
                document.body.classList.add('sb-collapsed');
            }
            updateThemeButton();
        })();

        function isLightTheme() {
            return document.documentElement.getAttribute('data-theme') === 'light';
        }

        function updateThemeButton() {
            const btn = document.getElementById('themeToggleBtn');
            if (!btn) return;
            const light = isLightTheme();
            btn.setAttribute('aria-pressed', light ? 'true' : 'false');
            btn.title = light ? 'Switch to Dark Mode' : 'Switch to Light Mode';
            btn.innerHTML = light
                ? '<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/></svg><span>Dark</span>'
                : '<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="5"/><line x1="12" y1="1" x2="12" y2="3"/><line x1="12" y1="21" x2="12" y2="23"/><line x1="4.22" y1="4.22" x2="5.64" y2="5.64"/><line x1="18.36" y1="18.36" x2="19.78" y2="19.78"/><line x1="1" y1="12" x2="3" y2="12"/><line x1="21" y1="12" x2="23" y2="12"/><line x1="4.22" y1="19.78" x2="5.64" y2="18.36"/><line x1="18.36" y1="5.64" x2="19.78" y2="4.22"/></svg><span>Light</span>';
        }

        function toggleTheme() {
            const next = isLightTheme() ? 'dark' : 'light';
            document.documentElement.setAttribute('data-theme', next);
            localStorage.setItem('cyberguard_theme', next);
            updateThemeButton();
        }

        function toggleSidebarCollapse() {
            document.body.classList.toggle('sb-collapsed');
            localStorage.setItem('cyberguard_sb_collapsed', document.body.classList.contains('sb-collapsed') ? '1' : '0');
        }

        function toggleMobileSidebar() {
            const side = document.getElementById('sidebar');
            if (side) side.classList.toggle('open');
        }

        function toggleProfileMenu(e) {
            e.stopPropagation();
            const menu = document.getElementById('profileDropdown');
            if (menu) menu.classList.toggle('open');
        }

        document.addEventListener('click', function() {
            const menu = document.getElementById('profileDropdown');
            if (menu) menu.classList.remove('open');
        });

        function togglePassword() {
            const input = document.getElementById('passwordInput');
            const btn = document.getElementById('pwToggleBtn');
            if (!input || !btn) return;
            if (input.type === 'password') {
                input.type = 'text';
                btn.setAttribute('aria-label', 'Hide password');
                btn.innerHTML = '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M17.94 17.94A10.94 10.94 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94"/><path d="M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19"/><line x1="1" y1="1" x2="23" y2="23"/></svg>';
            } else {
                input.type = 'password';
                btn.setAttribute('aria-label', 'Show password');
                btn.innerHTML = '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>';
            }
        }

        function validateLoginForm(form) {
            const u = form.user.value.trim();
            const p = form.pass.value;
            const errBox = document.getElementById('clientLoginErr');
            if (!u || !p) {
                if (errBox) {
                    errBox.textContent = 'Please enter both username and password.';
                    errBox.style.display = 'block';
                }
                return false;
            }
            return true;
        }

        function loadCsvFile(input) {
            if (!input.files || !input.files[0]) return;
            const reader = new FileReader();
            reader.onload = function(e) {
                const area = document.getElementById('csvTextarea');
                if (area) area.value = e.target.result || '';
            };
            reader.readAsText(input.files[0]);
        }

        function validateManualLog(form) {
            const ip = form.ip.value.trim();
            const dstIp = form.dstIp ? form.dstIp.value.trim() : '10.0.1.10';
            const port = parseInt(form.port.value, 10);
            const bytes = parseInt(form.bytes.value || '0', 10);
            const ipv4 = /^((25[0-5]|2[0-4]\\d|1?\\d?\\d)\\.){3}(25[0-5]|2[0-4]\\d|1?\\d?\\d)$/;
            if (!ipv4.test(ip) || (dstIp && !ipv4.test(dstIp))) {
                alert('Please enter valid IPv4 addresses (e.g. 203.0.113.45).');
                return false;
            }
            if (isNaN(port) || port < 1 || port > 65535) {
                alert('Destination port must be between 1 and 65535.');
                return false;
            }
            if (isNaN(bytes) || bytes < 0) {
                alert('Bytes transferred cannot be negative.');
                return false;
            }
            return true;
        }

        document.addEventListener('DOMContentLoaded', function() {
            updateThemeButton();
            let tip = document.getElementById('svgTip');
            if (!tip) {
                tip = document.createElement('div');
                tip.id = 'svgTip';
                tip.className = 'svg-tip';
                document.body.appendChild(tip);
            }
            document.querySelectorAll('[data-tip]').forEach(function(el) {
                el.addEventListener('mouseenter', function() {
                    tip.textContent = el.getAttribute('data-tip');
                    tip.style.display = 'block';
                });
                el.addEventListener('mousemove', function(e) {
                    tip.style.left = (e.clientX + 12) + 'px';
                    tip.style.top = (e.clientY - 28) + 'px';
                });
                el.addEventListener('mouseleave', function() {
                    tip.style.display = 'none';
                });
            });

            document.querySelectorAll('form').forEach(function(form) {
                form.addEventListener('submit', function() {
                    const btn = form.querySelector('button[type="submit"]');
                    if (btn && !btn.classList.contains('pw-toggle') && !btn.classList.contains('profile-trigger')) {
                        btn.classList.add('btn-loading');
                    }
                });
            });
        });
    """;
}
