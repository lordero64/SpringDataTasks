package com.egorov.springdatatasks.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;

@Slf4j
@Component
public class LoggingFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        long startTime = System.currentTimeMillis();

        // Логируем входящий запрос
        log.info("=== Authentication Request ===");
        log.info("Time: {}", LocalDateTime.now());
        log.info("Method: {}", request.getMethod());
        log.info("URI: {}", request.getRequestURI());
        log.info("Remote IP: {}", request.getRemoteAddr());
        log.info("User-Agent: {}", request.getHeader("User-Agent"));

        // Логируем авторизацию
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            log.info("Authorization header present with Bearer token");
        } else {
            log.info("No Bearer token found");
        }

        // Продолжаем цепочку фильтров
        filterChain.doFilter(request, response);

        long endTime = System.currentTimeMillis();

        // Логируем ответ
        log.info("=== Authentication Response ===");
        log.info("Status: {}", response.getStatus());
        log.info("Time taken: {} ms", (endTime - startTime));

        // Логируем успешную/неуспешную аутентификацию
        if (response.getStatus() == HttpServletResponse.SC_OK) {
            log.info("Authentication successful for request: {}", request.getRequestURI());
        } else if (response.getStatus() == HttpServletResponse.SC_UNAUTHORIZED) {
            log.warn("Authentication failed for request: {}", request.getRequestURI());
        } else if (response.getStatus() == HttpServletResponse.SC_FORBIDDEN) {
            log.warn("Access denied for request: {}", request.getRequestURI());
        }
    }

}

