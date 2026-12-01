package com.smartxerox.printer.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class PrinterAdminKeyFilter extends OncePerRequestFilter {
    private static final String HEADER = "X-Printer-Admin-Key";
    private final String configuredKey;
    public PrinterAdminKeyFilter(String configuredKey) { this.configuredKey = configuredKey == null ? "" : configuredKey; }
    @Override protected boolean shouldNotFilter(HttpServletRequest request) {
        String method = request.getMethod(); String path = request.getRequestURI();
        boolean register = "POST".equals(method) && "/api/v1/printers".equals(path);
        boolean status = "PATCH".equals(method) && path.matches("/api/v1/printers/[^/]+/status");
        boolean refill = "POST".equals(method) && path.matches("/api/v1/printers/[^/]+/inventory/refill");
        boolean consume = "POST".equals(method) && path.matches("/api/v1/printers/[^/]+/inventory/consume");
        boolean shopList = "GET".equals(method) && path.matches("/api/v1/printers/shop/[^/]+");
        return !(register || status || refill || consume || shopList);
    }
    @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                              FilterChain chain) throws ServletException, IOException {
        if (configuredKey.isBlank()) {
            response.setStatus(503); response.setContentType("application/json");
            response.getWriter().write("{\"status\":503,\"message\":\"Printer admin key is not configured\"}"); return;
        }
        String supplied = request.getHeader(HEADER);
        boolean valid = supplied != null && MessageDigest.isEqual(configuredKey.getBytes(StandardCharsets.UTF_8), supplied.getBytes(StandardCharsets.UTF_8));
        if (!valid) {
            response.setStatus(401); response.setContentType("application/json");
            response.getWriter().write("{\"status\":401,\"message\":\"Valid printer admin key required\"}"); return;
        }
        chain.doFilter(request, response);
    }
}
