package com.campussync.config;

import com.campussync.security.JwtAuthenticationFilter;
import com.campussync.security.UserDetailsServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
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

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final UserDetailsServiceImpl userDetailsService;
    private final JwtAuthenticationFilter jwtFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(cors -> cors.configure(http))
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // ── Auth (always public) ──────────────────────────────────────
                .requestMatchers("/api/auth/**").permitAll()

                // ── Events (public read) ──────────────────────────────────────
                .requestMatchers(HttpMethod.GET, "/api/events/featured").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/events/upcoming").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/events/stats").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/events/public").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/events/search").permitAll()
                // Individual event detail is public (isRegistered computed per user if token present)
                .requestMatchers(HttpMethod.GET, "/api/events/{id:[0-9]+}").permitAll()

                // ── Categories & Departments (public) ─────────────────────────
                .requestMatchers(HttpMethod.GET, "/api/categories/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/departments/**").permitAll()

                // ── Event mutations (admin only) ───────────────────────────────
                .requestMatchers(HttpMethod.POST, "/api/events").hasAnyRole("SUPER_ADMIN", "FACULTY", "DEPARTMENT_ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/events/**").hasAnyRole("SUPER_ADMIN", "FACULTY", "DEPARTMENT_ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/events/**").hasAnyRole("SUPER_ADMIN", "FACULTY", "DEPARTMENT_ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/events/admin/**").hasAnyRole("SUPER_ADMIN", "FACULTY", "DEPARTMENT_ADMIN")

                // ── Analytics (admin only) ─────────────────────────────────────
                .requestMatchers("/api/analytics/**").hasAnyRole("SUPER_ADMIN", "FACULTY", "DEPARTMENT_ADMIN")

                // ── Everything else requires authentication ────────────────────
                .anyRequest().authenticated()
            )
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
