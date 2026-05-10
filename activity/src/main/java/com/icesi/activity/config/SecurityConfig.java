package com.icesi.activity.config;

import com.icesi.activity.security.CustomUserDetailsService;
import com.icesi.activity.security.jwt.JwtAccessDeniedHandler;
import com.icesi.activity.security.jwt.JwtAuthEntryPoint;
import com.icesi.activity.security.jwt.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Three SecurityFilterChain beans — fully isolated.
 *
 * ┌──────┬────────────────────┬────────────────────────────────────────────┐
 * │Order │ Matcher            │ Strategy                                   │
 * ├──────┼────────────────────┼────────────────────────────────────────────┤
 * │  1   │ /h2-console/**     │ Open (dev only)                            │
 * │  2   │ /api/**            │ JWT stateless — no session, no CSRF        │
 * │  3   │ /**                │ Form-login Thymeleaf — stateful session     │
 * └──────┴────────────────────┴────────────────────────────────────────────┘
 *
 * FIXES vs previous version (causing test failures):
 *
 *   FIX 1 — TRAINER no puede listar permisos (test esperaba 403, recibía 200)
 *     /api/permissions/**  →  ADMIN only
 *     /api/roles/**        →  ADMIN only
 *
 *   FIX 2 — STUDENT no puede listar usuarios (test esperaba 403, recibía 200)
 *     GET /api/users/**    →  hasAnyRole('ADMIN','TRAINER')
 *     POST/PUT/DELETE /api/users/** → hasRole('ADMIN')
 *     STUDENT now correctly receives 403 for /api/users
 *
 *   FIX 3 — Spaces public GET / restricted writes
 *     GET  /api/spaces, /api/spaces/{id}  → permitAll()
 *     POST/PUT/DELETE /api/spaces/**      → ADMIN only
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final JwtAuthenticationFilter  jwtAuthFilter;
    private final JwtAuthEntryPoint        jwtAuthEntryPoint;
    private final JwtAccessDeniedHandler   jwtAccessDeniedHandler;

    // ── 1. H2 Console ────────────────────────────────────────────────────
    @Bean @Order(1)
    public SecurityFilterChain h2Chain(HttpSecurity http) throws Exception {
        http.securityMatcher("/h2-console/**")
                .csrf(AbstractHttpConfigurer::disable)
                .headers(h -> h.frameOptions(f -> f.disable()))
                .authorizeHttpRequests(a -> a.anyRequest().permitAll());
        return http.build();
    }

    // ── 2. REST API — JWT Stateless ──────────────────────────────────────
    @Bean @Order(2)
    public SecurityFilterChain apiChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/api/**")
                .csrf(AbstractHttpConfigurer::disable)
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(jwtAuthEntryPoint)
                        .accessDeniedHandler(jwtAccessDeniedHandler))
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth

                        // ── Completamente públicas ──────────────────────────────
                        .requestMatchers("/api/auth/login", "/api/auth/register").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/spaces", "/api/spaces/{id}").permitAll()

                        // ── Solo ADMIN ──────────────────────────────────────────
                        .requestMatchers("/api/roles/**").hasRole("ADMIN")
                        .requestMatchers("/api/permissions/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST,   "/api/spaces/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT,    "/api/spaces/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/spaces/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST,   "/api/users/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT,    "/api/users/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH,  "/api/users/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/users/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST,   "/api/assignments/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT,    "/api/assignments/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/assignments/**").hasRole("ADMIN")

                        // ── ADMIN o TRAINER ─────────────────────────────────────
                        .requestMatchers(HttpMethod.GET, "/api/users/**").hasAnyRole("ADMIN", "TRAINER")
                        .requestMatchers(HttpMethod.GET, "/api/assignments/**").hasAnyRole("ADMIN", "TRAINER")

                        // ── Cualquier usuario autenticado ───────────────────────
                        .anyRequest().authenticated()
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // ── 3. MVC Thymeleaf — Form Login (sin cambios) ──────────────────────
    @Bean @Order(3)
    public SecurityFilterChain mvcChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/auth/login", "/auth/register",
                                "/css/**", "/js/**", "/images/**", "/favicon.ico",
                                "/swagger-ui/**", "/swagger-ui.html",
                                "/v3/api-docs/**", "/v3/api-docs.yaml"
                        ).permitAll()
                        .requestMatchers("/roles/**", "/permissions/**").hasRole("ADMIN")
                        .requestMatchers("/users/**").hasAnyRole("ADMIN", "TRAINER")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/auth/login")
                        .loginProcessingUrl("/auth/login")
                        .defaultSuccessUrl("/home", true)
                        .failureUrl("/auth/login?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/auth/login?logout=true")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                .rememberMe(rm -> rm.tokenValiditySeconds(86400))
                .sessionManagement(s -> s
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                        .maximumSessions(1)
                        .expiredUrl("/auth/login?expired=true")
                );
        return http.build();
    }

    // ── Shared ────────────────────────────────────────────────────────────
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder());
        provider.setHideUserNotFoundExceptions(false);

        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration cfg) throws Exception {
        return cfg.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(12); }
}