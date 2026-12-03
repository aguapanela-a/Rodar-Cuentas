package com.example.midliquidacion.infraestructura.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Component
public class SecretKeyFiltro extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(SecretKeyFiltro.class);

    public static final String SECRET_KEY_HEADER = "X-Gateway-Secret";

    private final String secretKey;

    public SecretKeyFiltro(@Value("${api.secret.key}") String secretKey) {
        if (secretKey.isBlank()) {
            throw new IllegalStateException("api.secret.key / API_SECRET_KEY must be configured");
        }
        this.secretKey = secretKey;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String contextPath = request.getContextPath();
        String requestPath = request.getRequestURI().substring(contextPath.length());
        return ("GET".equals(request.getMethod()) && "/health".equals(requestPath))
                || ("POST".equals(request.getMethod()) && "/webhook-stripe".equals(requestPath));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String providedKey = request.getHeader(SECRET_KEY_HEADER);
        if (providedKey == null || !MessageDigest.isEqual(
                secretKey.getBytes(StandardCharsets.UTF_8),
                providedKey.getBytes(StandardCharsets.UTF_8))) {
            log.warn("401 en {} {} (header {} presente: {})",
                    request.getMethod(), request.getRequestURI(), SECRET_KEY_HEADER, providedKey != null);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.getWriter().write("""
                    {"codigo":"acceso_no_autorizado","mensaje":"Acceso no autorizado","detalle":{}}
                    """.trim());
            return;
        }
        filterChain.doFilter(request, response);
    }
}
