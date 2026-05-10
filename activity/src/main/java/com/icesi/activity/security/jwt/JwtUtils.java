package com.icesi.activity.security.jwt;

import com.icesi.activity.security.CustomUserDetails;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Generates and validates JWTs.
 *
 * Claims in every token:
 *   sub         → user email              (standard)
 *   id          → user DB primary key
 *   name        → display name
 *   roles       → ["ROLE_ADMIN", ...]
 *   permissions → ["CREATE_ROUTINE", ...]
 *   iat / exp   → issued-at / expiration  (standard)
 */
@Component
public class JwtUtils {

    private static final Logger log = LoggerFactory.getLogger(JwtUtils.class);

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.expiration:86400000}")
    private long jwtExpirationMs;

    private SecretKey signingKey;

    @PostConstruct
    public void init() {
        this.signingKey = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    // ── Generate ───────────────────────────────────────────────────────────
    public String generateToken(Authentication authentication) {
        CustomUserDetails p = (CustomUserDetails) authentication.getPrincipal();

        List<String> roles = p.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .collect(Collectors.toList());

        List<String> permissions = p.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> !a.startsWith("ROLE_"))
                .collect(Collectors.toList());

        Date now = new Date();
        return Jwts.builder()
                .subject(p.getUsername())
                .claim("id",          p.getId())
                .claim("name",        p.getName())
                .claim("roles",       roles)
                .claim("permissions", permissions)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + jwtExpirationMs))
                .signWith(signingKey)
                .compact();
    }

    // ── Extraction ─────────────────────────────────────────────────────────
    public String getEmailFromToken(String token) { return parseClaims(token).getSubject(); }

    public Long getIdFromToken(String token) {
        Object id = parseClaims(token).get("id");
        return id != null ? Long.valueOf(id.toString()) : null;
    }

    @SuppressWarnings("unchecked")
    public List<String> getRolesFromToken(String token) {
        Object v = parseClaims(token).get("roles");
        return v instanceof List<?> l ? (List<String>) l : List.of();
    }

    @SuppressWarnings("unchecked")
    public List<String> getPermissionsFromToken(String token) {
        Object v = parseClaims(token).get("permissions");
        return v instanceof List<?> l ? (List<String>) l : List.of();
    }

    public Date getIssuedAt(String token)   { return parseClaims(token).getIssuedAt(); }
    public Date getExpiration(String token)  { return parseClaims(token).getExpiration(); }

    // ── Validation ─────────────────────────────────────────────────────────
    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (ExpiredJwtException e)    { log.warn("JWT expirado: {}",      e.getMessage()); }
        catch (UnsupportedJwtException e)  { log.warn("JWT no soportado: {}",  e.getMessage()); }
        catch (MalformedJwtException e)    { log.warn("JWT malformado: {}",     e.getMessage()); }
        catch (SecurityException e)        { log.warn("Firma inválida: {}",     e.getMessage()); }
        catch (IllegalArgumentException e) { log.warn("Claims vacíos: {}",      e.getMessage()); }
        return false;
    }

    private Claims parseClaims(String token) {
        return Jwts.parser().verifyWith(signingKey).build()
                .parseSignedClaims(token).getPayload();
    }
}