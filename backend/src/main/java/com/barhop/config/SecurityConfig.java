package com.barhop.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Security configuration.
 *
 * Current state: GET endpoints are public; all other requests are also
 * permitted temporarily so the team can develop and test without auth.
 *
 * ─── TODO: Person 1 (auth/users module) ──────────────────────────
 *  1. Create JwtFilter (extends OncePerRequestFilter) that reads the
 *     Authorization header, validates the JWT and sets the
 *     SecurityContextHolder.
 *  2. Register it:
 *       .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
 *  3. Replace the last .anyRequest().permitAll() with:
 *       .anyRequest().authenticated()
 *  4. Add PasswordEncoder @Bean here or in a separate config.
 * ─────────────────────────────────────────────────────────────────
 */
@Configuration
@EnableMethodSecurity   // enables @PreAuthorize / @PostAuthorize on service/controller methods
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // ── always public ─────────────────────────────────────────
                        .requestMatchers("/api/health").permitAll()
                        // Swagger UI (springdoc)
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()

                        // ── read-only event/bar endpoints are public ──────────────
                        .requestMatchers(HttpMethod.GET, "/api/events/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/bars/**").permitAll()

                        // ── TEMPORARY: remove when JWT filter is in place ─────────
                        .anyRequest().permitAll()
                )
                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(
                "http://localhost:5173",  // Vite dev server
                "http://localhost:80"     // Nginx in Docker
        ));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
