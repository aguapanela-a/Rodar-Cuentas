package co.edu.uni.rodar.cuentas.seguridad;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Component
public class SecretKeyFiltro extends OncePerRequestFilter {

    public static final String SECRET_KEY_HEADER = "X-Gateway-Secret";

    private final String secretKey;

    public SecretKeyFiltro(@Value("${API_SECRET_KEY:}") String apiSecretKey,
                           @Value("${GATEWAY_SECRET:}") String gatewaySecret) {
        this.secretKey = apiSecretKey.isBlank() ? gatewaySecret : apiSecretKey;
        if (this.secretKey.isBlank()) {
            throw new IllegalStateException("API_SECRET_KEY or GATEWAY_SECRET must be configured");
        }
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String contextPath = request.getContextPath();
        String requestPath = request.getRequestURI().substring(contextPath.length());
        return "GET".equals(request.getMethod()) && "/health".equals(requestPath);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String providedKey = request.getHeader(SECRET_KEY_HEADER);
        if (!matchesSecret(providedKey)) {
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

    private boolean matchesSecret(String providedKey) {
        return providedKey != null && MessageDigest.isEqual(
                secretKey.getBytes(StandardCharsets.UTF_8),
                providedKey.getBytes(StandardCharsets.UTF_8));
    }
}
