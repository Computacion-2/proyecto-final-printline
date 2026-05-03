package com.icesi.activity.security.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * JWT Authentication Filter.
 *
 * Runs ONLY for /api/** requests (MVC Thymeleaf paths skip it via shouldNotFilter).
 *
 * Flow:
 *  1. Extract "Bearer <token>" from Authorization header.
 *  2. Validate signature + expiration.
 *  3. Build authorities directly from token claims (stateless, meaning no DB call).
 *     → roles    → granted as-is (e.g. "ROLE_ADMIN")
 *     → permissions → granted as-is (e.g. "CREATE_ROUTINE")
 *  4. Set UsernamePasswordAuthenticationToken in SecurityContextHolder.
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtUtils jwtUtils;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        try {
            String token = extractBearerToken(request);

            if (StringUtils.hasText(token) && jwtUtils.validateToken(token)) {

                // Build authorities from claims (stateless — no DB round-trip)
                List<SimpleGrantedAuthority> authorities = new ArrayList<>();

                jwtUtils.getRolesFromToken(token).stream()
                        .map(SimpleGrantedAuthority::new)
                        .forEach(authorities::add);

                jwtUtils.getPermissionsFromToken(token).stream()
                        .map(SimpleGrantedAuthority::new)
                        .forEach(authorities::add);

                String email = jwtUtils.getEmailFromToken(token);

                UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(email, null, authorities);
                auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        } catch (Exception e) {
            log.error("Error procesando autenticación JWT: {}", e.getMessage());
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Extracts the raw JWT from the Authorization header.
     * Expects: "Authorization: Bearer <token>"
     */
    private String extractBearerToken(HttpServletRequest request) {
        String headerAuth = request.getHeader("Authorization");
        if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
            return headerAuth.substring(7);
        }
        return null;
    }

    /**
     * This filter only applies to /api/** requests.
     * MVC / Thymeleaf routes use Spring Session (form login) instead.
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return !path.startsWith("/api/");
    }
}