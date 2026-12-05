package com.nutriscan.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

/**
 * Spring Security configuration for NutriScan (Increments 1, 2, & 3):
 * - Session-based authentication with JSESSIONID
 * - BCrypt password hashing
 * - CORS configuration for React frontend (localhost:5173)
 * - Public endpoints: registration, local login, forgot-password, reset-password
 * - Protected endpoints: /api/me, /api/profile/**, /api/auth/change-password,
 *   /api/target/**, /api/meals/**, /api/products/**
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // 1. Tells Spring to use standard HTTP Sessions (JSESSIONID)
    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    // 2. Configures the security filter chain
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> {}) // Uses CorsConfig
            .csrf(csrf -> csrf.disable())
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, authException) -> {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json");
                    response.getWriter().write("{\"error\":\"Unauthorized: Authentication required\",\"status\":401}");
                })
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.setContentType("application/json");
                    response.getWriter().write("{\"error\":\"Forbidden: Access denied\",\"status\":403}");
                })
            )
            .authorizeHttpRequests(auth -> auth
                // Authenticated password change requires STUDENT role
                .requestMatchers("/api/auth/change-password").hasRole("STUDENT")
                // Public authentication endpoints
                .requestMatchers(
                    "/api/auth/register",
                    "/api/auth/login",
                    "/api/auth/logout",
                    "/api/auth/forgot-password",
                    "/api/auth/reset-password"
                ).permitAll()
                // Protected Student features (Increment 1, 2, 3)
                .requestMatchers("/api/profile", "/api/profile/**").hasRole("STUDENT")
                .requestMatchers("/api/me").hasRole("STUDENT")
                .requestMatchers("/api/target", "/api/target/**").hasRole("STUDENT")
                .requestMatchers("/api/meals", "/api/meals/**").hasRole("STUDENT")
                .requestMatchers("/api/products", "/api/products/**").hasRole("STUDENT")
                // Deny any other /api/** route unless authenticated as STUDENT
                .requestMatchers("/api/**").hasRole("STUDENT")
                // Root status, error endpoint, and OAuth2 callbacks
                .requestMatchers("/", "/error", "/oauth2/**", "/login/**").permitAll()
                .anyRequest().authenticated()
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
            );

        return http.build();
    }

    // 3. AuthenticationManager bean for AuthController
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }
}
