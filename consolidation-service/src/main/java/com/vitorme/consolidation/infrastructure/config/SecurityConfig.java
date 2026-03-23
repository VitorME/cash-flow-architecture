package com.vitorme.consolidation.infrastructure.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.vitorme.consolidation.infrastructure.web.handler.FakeJwtAuthHandler;
import com.vitorme.consolidation.infrastructure.web.handler.HttpHandler;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@EnableWebSecurity
@EnableMethodSecurity
@Configuration
public class SecurityConfig {

    public static final String[] PUBLIC_PATHS_PATTERNS = {
        "/public/**",
        "/swagger-ui/**",
        "/v3/api-docs/**",
        "/actuator/health"
    };

    public static final List<String> PUBLIC_PATHS = List.of(PUBLIC_PATHS_PATTERNS)
        .stream()
        .map(a -> a.replaceAll("/\\*\\*", ""))
        .toList();

    private final FakeJwtAuthHandler filter;
    private final HttpHandler httpHandler;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(PUBLIC_PATHS_PATTERNS).permitAll()
                .anyRequest().authenticated()
            )
            .addFilterBefore(filter, UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(httpHandler, FakeJwtAuthHandler.class)
            .build();
    }

}
