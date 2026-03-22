package com.egorov.springdatatasks.security;

import com.egorov.springdatatasks.entity.User;
import com.egorov.springdatatasks.service.OurUserDetailedService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JWTUtils jwtUtils;
    private final OurUserDetailedService detailedService;

    @Autowired
    public JwtAuthenticationFilter(JWTUtils jwtUtils, OurUserDetailedService detailedService) {
        this.jwtUtils = jwtUtils;
        this.detailedService = detailedService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String username;

        // Шаг 1: Извлечение заголовка авторизации из запроса
        log.debug("Processing request: {} {}", request.getMethod(), request.getRequestURI());

        // Шаг 2: Проверка наличия заголовка авторизации
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.debug("No JWT token found in request headers");
            filterChain.doFilter(request, response);
            return;
        }

        // Шаг 3: Извлечение токена из заголовка
        jwt = authHeader.substring(7);
        log.debug("JWT token extracted: {}...", jwt.substring(0, Math.min(jwt.length(), 20)));

        try {
            // Шаг 4: Извлечение имени пользователя из JWT токена
            username = jwtUtils.extractUsername(jwt);
            log.debug("Extracted username from token: {}", username);

            // Шаг 5: Проверка валидности токена и аутентификации
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                // Загружаем пользователя из базы данных
                UserDetails userDetails = detailedService.loadUserByUsername(username);
                User user = (User) userDetails;

                // Проверяем, заблокирован ли аккаунт
                if (!user.isAccountNonLocked()) {
                    log.warn("Account is locked for user: {}", username);
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.setContentType("application/json");
                    response.getWriter().write("{\"error\": \"Account is locked. Please contact administrator.\"}");
                    return;
                }

                // Проверяем валидность токена
                if (jwtUtils.isTokenValid(jwt, userDetails)) {
                    log.debug("Token is valid for user: {}", username);

                    // Шаг 6: Создание нового контекста безопасности
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );

                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);

                    log.debug("Authentication set in SecurityContext for user: {} with roles: {}",
                            username, userDetails.getAuthorities());
                } else {
                    log.warn("Token is invalid or expired for user: {}", username);
                }
            }
        } catch (Exception e) {
            log.error("Error processing JWT token: {}", e.getMessage());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Invalid or expired token\"}");
            return;
        }

        // Шаг 7: Передача запроса на дальнейшую обработку в фильтрующий цепочке
        filterChain.doFilter(request, response);
    }
}
