package com.observa.apigateway.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletRequestWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    // Explicit logger instead of Lombok @Slf4j (annotation processing may be unavailable)
    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    @Value("${jwt.secret}")
    private String secretKey;

    // Paths that DON'T need authentication
    private static final List<String> PUBLIC_PATHS = Arrays.asList(
            "/api/auth/register",
            "/api/auth/login",
            "/api/auth/refresh-token",
            "/api/auth/health",
            "/api/gateway/health",
            "/api/gateway/info",
            "/fallback",
            "/actuator"
    );

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        log.debug("Processing request: {}", path);

        // Skip auth for public paths
        if (isPublicPath(path)) {
            log.debug("Public path - skipping JWT: {}", path);
            filterChain.doFilter(request, response);
            return;
        }

        // Check Authorization header
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("Missing/Invalid Authorization header: {}", path);
            sendUnauthorized(response,
                    "Missing or invalid Authorization header");
            return;
        }

        String token = authHeader.substring(7);

        try {
            Claims claims = validateToken(token);

            // Extract user info
            String email = claims.getSubject();
            String userId = claims.get("userId", String.class);
            String role = claims.get("role", String.class);
            String orgId = claims.get("orgId", String.class);

            log.debug("Authenticated user: {} ({})", email, role);

            // Wrap request to add custom headers for downstream
            HttpServletRequest wrappedRequest =
                    new HeaderAddingRequestWrapper(request, Map.of(
                            "X-User-Email", email != null ? email : "",
                            "X-User-Id", userId != null ? userId : "",
                            "X-User-Role", role != null ? role : "",
                            "X-Org-Id", orgId != null ? orgId : ""
                    ));

            // Set Spring Security context
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            email,
                            null,
                            List.of(new SimpleGrantedAuthority(role))
                    );

            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

            filterChain.doFilter(wrappedRequest, response);

        } catch (Exception e) {
            log.error("JWT validation failed: {}", e.getMessage());
            sendUnauthorized(response, "Invalid or expired token");
        }
    }

    private boolean isPublicPath(String path) {
        return PUBLIC_PATHS.stream()
                .anyMatch(path::startsWith);
    }

    private Claims validateToken(String token) {
        SecretKey key = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(secretKey));

        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private void sendUnauthorized(
            HttpServletResponse response,
            String message) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(
                MediaType.APPLICATION_JSON_VALUE);

        Map<String, Object> errorResponse = Map.of(
                "success", false,
                "message", message,
                "status", "UNAUTHORIZED",
                "timestamp", LocalDateTime.now().toString()
        );

        ObjectMapper mapper = new ObjectMapper();
        response.getWriter().write(
                mapper.writeValueAsString(errorResponse));
    }

    // Helper class to add custom headers
    private static class HeaderAddingRequestWrapper
            extends HttpServletRequestWrapper {

        private final Map<String, String> customHeaders;

        public HeaderAddingRequestWrapper(
                HttpServletRequest request,
                Map<String, String> headers) {
            super(request);
            this.customHeaders = new HashMap<>(headers);
        }

        @Override
        public String getHeader(String name) {
            String value = customHeaders.get(name);
            if (value != null) {
                return value;
            }
            return super.getHeader(name);
        }

        @Override
        public Enumeration<String> getHeaderNames() {
            Set<String> names = new HashSet<>(customHeaders.keySet());
            Enumeration<String> originalNames = super.getHeaderNames();
            while (originalNames.hasMoreElements()) {
                names.add(originalNames.nextElement());
            }
            return Collections.enumeration(names);
        }
    }
}