package com.icesi.activity.config;

import com.icesi.activity.security.CustomUserDetailsService;
import com.icesi.activity.security.jwt.JwtAuthEntryPoint;
import com.icesi.activity.security.jwt.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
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
 * Security configuration with THREE SecurityFilterChain beans.
 *
 * ┌──────────┬─────────────────────────────────────────────────────────────┐
 * │ Order 1  │ /h2-console/**  →  open (dev only, no auth)                │
 * │ Order 2  │ /api/**         →  JWT stateless (no session, no CSRF)     │
 * │ Order 3  │ /**             →  MVC form-login Thymeleaf (session)       │
 * └──────────┴─────────────────────────────────────────────────────────────┘
 *
 * The two REST and MVC chains are completely ISOLATED:
 *  - REST:  JwtAuthenticationFilter validates Bearer token, no session created
 *  - MVC:   Spring Session + form-login, no JWT involved
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final JwtAuthenticationFilter  jwtAuthFilter;
    private final JwtAuthEntryPoint        jwtAuthEntryPoint;

    // ── Chain 1: H2 Console (dev only) ───────────────────────────────────────
    @Bean @Order(1)
    public SecurityFilterChain h2Chain(HttpSecurity http) throws Exception {
        http.securityMatcher("/h2-console/**")
                .csrf(AbstractHttpConfigurer::disable)
                .headers(h -> h.frameOptions(f -> f.disable()))
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }

    // ── Chain 2: REST API — JWT Stateless ────────────────────────────────────
    @Bean @Order(2)
    public SecurityFilterChain apiChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/api/**")
                .csrf(AbstractHttpConfigurer::disable)
                .exceptionHandling(ex -> ex.authenticationEntryPoint(jwtAuthEntryPoint))
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth

                        // ── Public endpoints (no token required) ──
                        .requestMatchers(
                                "/api/auth/login",
                                "/api/auth/register"
                        ).permitAll()

                        // ── Spaces: GET list is public; management requires ADMIN ──
                        .requestMatchers(org.springframework.http.HttpMethod.GET,
                                "/api/spaces", "/api/spaces/{id}"
                        ).permitAll()

                        // ── ADMIN only ──
                        .requestMatchers(
                                "/api/roles/**",
                                "/api/permissions/**"
                        ).hasRole("ADMIN")

                        // ── ADMIN or TRAINER ──
                        .requestMatchers(
                                "/api/users/**",
                                "/api/assignments/**"
                        ).hasAnyRole("ADMIN", "TRAINER")

                        // ── All other /api/** require authentication ──
                        .anyRequest().authenticated()
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // ── Chain 3: MVC / Thymeleaf — Form Login (UNCHANGED BEHAVIOUR) ──────────
    @Bean @Order(3)
    public SecurityFilterChain mvcChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // Public MVC pages
                        .requestMatchers(
                                "/auth/login", "/auth/register",
                                "/css/**", "/js/**", "/images/**", "/favicon.ico"
                        ).permitAll()
                        // Admin-only pages
                        .requestMatchers("/roles/**", "/permissions/**").hasRole("ADMIN")
                        // Users list visible to admin + trainer
                        .requestMatchers("/users/**").hasAnyRole("ADMIN", "TRAINER")
                        // Everything else: authenticated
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

    // ── Shared Authentication Beans ───────────────────────────────────────────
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
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}