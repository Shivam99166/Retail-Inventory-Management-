package com.retailinventory.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * Logs safe server-side request execution durations without recording headers,
 * query parameters, request bodies, credentials, tokens, or personal data.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class RequestTimingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestTimingFilter.class);
    private static final long SLOW_REQUEST_THRESHOLD_MS = 1000L;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {
        long startNanos = System.nanoTime();
        try {
            filterChain.doFilter(request, response);
        } finally {
            long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos);
            String path = request.getRequestURI();
            String method = request.getMethod();
            int status = response.getStatus();

            if ("/api/health".equals(path) || "/health".equals(path) || "/api/ping".equals(path)) {
                log.debug("[HTTP] {} {} -> {} ({} ms)", method, path, status, elapsedMs);
            } else if (elapsedMs >= SLOW_REQUEST_THRESHOLD_MS) {
                log.warn("[SLOW HTTP] {} {} -> {} ({} ms)", method, path, status, elapsedMs);
            } else if (path != null && path.startsWith("/api/")) {
                log.info("[HTTP] {} {} -> {} ({} ms)", method, path, status, elapsedMs);
            }
        }
    }
}
