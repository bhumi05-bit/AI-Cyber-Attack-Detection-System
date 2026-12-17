package com.cyberguard.controller;

import com.cyberguard.service.AuthService;
import com.cyberguard.util.HttpUtil;
import com.cyberguard.util.ValidationUtil;
import com.cyberguard.view.AuthView;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Map;

/**
 * Handles /login and /logout authentication workflows and session cookies.
 */
public class AuthController {
    private static final String SESSION_COOKIE = "SID";
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    public void handleLogin(HttpExchange ex) throws IOException {
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> form = HttpUtil.parseFormOrQuery(HttpUtil.readBody(ex));
            String user = form.getOrDefault("user", "");
            String pass = form.getOrDefault("pass", "");
            if (ValidationUtil.isBlank(user) || ValidationUtil.isBlank(pass)) {
                HttpUtil.send(ex, 200, "text/html", AuthView.renderLogin("Username and password are required."));
                return;
            }
            String sid = authService.login(user, pass);
            if (sid != null) {
                ex.getResponseHeaders().add("Set-Cookie", SESSION_COOKIE + "=" + sid + "; Path=/; HttpOnly; SameSite=Lax");
                HttpUtil.redirect(ex, "/dashboard");
            } else {
                HttpUtil.send(ex, 200, "text/html", AuthView.renderLogin("Invalid username or password."));
            }
        } else {
            HttpUtil.send(ex, 200, "text/html", AuthView.renderLogin(null));
        }
    }

    public void handleLogout(HttpExchange ex) throws IOException {
        String sid = HttpUtil.getCookie(ex, SESSION_COOKIE);
        authService.logout(sid);
        ex.getResponseHeaders().add("Set-Cookie", SESSION_COOKIE + "=; Path=/; Max-Age=0; HttpOnly");
        HttpUtil.redirect(ex, "/login");
    }
}
