
package com.privatebustracker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthenticationProvider authenticationProvider) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .authorizeHttpRequests(auth -> auth

                // Public HTML pages and static resources
                .requestMatchers(
                    "/",
                    "/index.html",
                    "/login.html",
                    "/bus-dashboard.html",
                    "/admin-dashboard.html",
                    "/css/**",
                    "/js/**",
                    "/favicon.ico",
                    "/api/status",
                    "/api/auth/**",
                    "/swagger-ui/**",
                    "/v3/api-docs/**"
                ).permitAll()

                // Admin-only endpoints
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/bus-accounts/**").hasRole("ADMIN")

                // Bus-only endpoints
                .requestMatchers("/api/bus/**").hasRole("BUS")

                // Bus account can access only its own schedules
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/schedules/my-schedules"
                ).hasRole("BUS")

                // Only Admin can access schedules by bus ID
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/schedules/bus/**"
                ).hasRole("ADMIN")

                // Only Admin can view all schedules
             // Passengers and Admin can view all schedules
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/schedules"
                ).permitAll()

                // Only Admin can view an individual schedule
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/schedules/{id}"
                ).hasRole("ADMIN")

                // Passengers can search schedules by route
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/schedules/route/**"
                ).permitAll()

                // Public passenger GET endpoints
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/buses/**",
                    "/api/routes/**",
                    "/api/stops/**",
                    "/api/route-stops/**",
                    "/api/availability/**",
                    "/api/schedule-stop-times/schedule/**"
                ).permitAll()

                // Admin management endpoints
                .requestMatchers(
                    "/api/buses/**",
                    "/api/routes/**",
                    "/api/stops/**",
                    "/api/route-stops/**",
                    "/api/schedules/**"
                ).hasRole("ADMIN")

                // Bus accounts can update availability
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/availability/**"
                ).hasRole("BUS")

                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/availability/**"
                ).hasRole("BUS")

                // Bus accounts can view their own schedule timings
                .requestMatchers(
                    "/api/schedule-stop-times/my-schedule/**"
                ).hasRole("BUS")

                // All other requests require authentication
                .anyRequest().authenticated()
            )

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .authenticationProvider(authenticationProvider)

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationProvider provider) {

        return new ProviderManager(provider);
    }
}
