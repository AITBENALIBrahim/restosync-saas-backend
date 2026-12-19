package com.example.RestoSync.security;

import com.example.RestoSync.multitenancy.TenantContext;
import com.example.RestoSync.multitenancy.TenantFilter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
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
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.time.LocalDateTime;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    // ⚠️ Replace AuthTokenFilter with the class name of the JWT filter located in your security folder
    private final JwtAuthenticationFilter jwtAuthTokenFilter;
    private final TenantFilter tenantFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthTokenFilter, TenantFilter tenantFilter) {
        this.jwtAuthTokenFilter = jwtAuthTokenFilter;
        this.tenantFilter = tenantFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:5173", "http://localhost:3000"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-Branch-Id"));
        config.setExposedHeaders(List.of("Authorization"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.cors(cors -> cors.configurationSource(corsConfigurationSource())).csrf(AbstractHttpConfigurer::disable).sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)).exceptionHandling(ex -> ex.authenticationEntryPoint((request, response, authException) -> {
            writeJsonError(response, HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized Access", "Please log in first or renew your session token (JWT).", request.getRequestURI());
        }).accessDeniedHandler((request, response, accessDeniedException) -> {
            writeJsonError(response, HttpServletResponse.SC_FORBIDDEN, "Access Denied", "You do not have sufficient permissions to access this resource!", request.getRequestURI());
        })).authorizeHttpRequests(auth -> auth.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll().requestMatchers("/api/auth/**").permitAll().requestMatchers(HttpMethod.GET, "/api/menu", "/api/menu/**").permitAll().requestMatchers("/actuator/health", "/actuator/info").permitAll().requestMatchers("/actuator/**").hasRole("MANAGER").requestMatchers("/api/payments/**").hasAnyRole("CASHIER", "MANAGER").requestMatchers("/api/pos/**").hasAnyRole("CASHIER", "MANAGER").requestMatchers("/api/kds/**").hasAnyRole("KITCHEN", "MANAGER").requestMatchers("/api/analytics/**", "/api/inventory/**", "/api/branches/**").hasRole("MANAGER").anyRequest().authenticated());

        http.addFilterBefore(tenantFilter, UsernamePasswordAuthenticationFilter.class);
        http.addFilterBefore(jwtAuthTokenFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    private void writeJsonError(HttpServletResponse response, int status, String error, String message, String path) throws java.io.IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        String json = """
                {
                    "timestamp":"%s",
                    "status": "%d",
                    "error":"%s",
                    "message":"%s",
                    "path":"%s",
                    "branchCode":"%s"
                }
                """.formatted(
                LocalDateTime.now(),
                status,
                error,
                message,
                path,
                TenantContext.getCurrentBranch());
        response.getWriter().write(json);
    }
}