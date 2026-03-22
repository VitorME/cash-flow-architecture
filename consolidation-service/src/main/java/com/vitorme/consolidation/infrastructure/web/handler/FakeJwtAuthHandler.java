package com.vitorme.consolidation.infrastructure.web.handler;

import static com.vitorme.consolidation.infrastructure.config.SecurityConfig.PUBLIC_PATHS;
import static java.util.Objects.nonNull;

import java.io.IOException;
import java.util.Base64;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vitorme.consolidation.infrastructure.web.util.IHttpLogUtils;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class FakeJwtAuthHandler extends OncePerRequestFilter implements IHttpLogUtils {

    public static final String  HEADER_NAME        = "Authorization";
    public static final String  HEADER_PREFIX      = "Bearer ";
    public static final Integer HEADER_PREFIX_SIZE = HEADER_PREFIX.length();
    public static final String  ROLE_PREFIX        = "ROLE_";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        if (isPublic(request)) {
            filterChain.doFilter(request, response);
            return;
        }
        String header = request.getHeader(HEADER_NAME);
        if (nonNull(header) && header.startsWith(HEADER_PREFIX)) {
            String token = header.substring(HEADER_PREFIX_SIZE);
            try {
                JwtPayload payload = decodeJwt(token);
                String username = payload.sub();
                List<String> roles = payload.roles();
                List<SimpleGrantedAuthority> authorities = roles.stream()
                    .map(this::mapRole)
                    .toList();
                UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                    username,
                    null,
                    authorities
                );
                SecurityContextHolder.getContext().setAuthentication(auth);

            } catch (Exception ex) {
                log.warn("Invalid fake JWT: {}", ex.getMessage());
            }
        } else {
            logDenied(request, "no proper JWT");
        }

        filterChain.doFilter(request, response);
    }

    private boolean isPublic(HttpServletRequest request) {
        String path = request.getRequestURI();
        return PUBLIC_PATHS.stream().anyMatch(path::startsWith);
    }

    private SimpleGrantedAuthority mapRole(String roleName) {
        return new SimpleGrantedAuthority(ROLE_PREFIX + roleName.toUpperCase());
    }

    private JwtPayload decodeJwt(String token) throws Exception {
        String[] parts = token.split("\\.");
        if (parts.length < 2) {
            throw new IllegalArgumentException("Invalid JWT format");
        }
        String payloadJson = new String(Base64.getUrlDecoder().decode(parts[1]));
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(payloadJson, JwtPayload.class);
    }

    public static record JwtPayload(
        String sub,
        List<String> roles
    ) {}

}
