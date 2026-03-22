package com.egorov.springdatatasks.controller;

import com.egorov.springdatatasks.dto.AuthRequest;
import com.egorov.springdatatasks.dto.AuthResponse;
import com.egorov.springdatatasks.entity.User;
import com.egorov.springdatatasks.repository.UserRepository;
import com.egorov.springdatatasks.security.JWTUtils;
import com.egorov.springdatatasks.service.OurUserDetailedService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JWTUtils jwtUtils;
    private final OurUserDetailedService userDetailsService;
    private final UserRepository userRepository;

    @Autowired
    public AuthController(AuthenticationManager authenticationManager, JWTUtils jwtUtils, OurUserDetailedService userDetailsService, UserRepository userRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
        this.userDetailsService = userDetailsService;
        this.userRepository = userRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest authRequest) {
        log.info("Login attempt for user: {}", authRequest.getUsername());

        try {
            // Получаем пользователя для проверки блокировки
            User user = userRepository.findByUsername(authRequest.getUsername())
                    .orElse(null);

            // Проверяем, заблокирован ли аккаунт
            if (user != null && !user.isAccountNonLocked()) {
                log.warn("Login attempt on locked account: {}", authRequest.getUsername());

                // Проверяем, прошло ли время блокировки (например, 30 минут)
                if (user.getLockTime() != null &&
                        user.getLockTime().plusMinutes(30).isBefore(LocalDateTime.now())) {
                    // Разблокируем аккаунт через 30 минут
                    user.resetFailedAttempts();
                    userRepository.save(user);
                    log.info("Account unlocked after timeout: {}", authRequest.getUsername());
                } else {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body(Map.of("error", "Account is locked. Please try again later."));
                }
            }

            // Пытаемся аутентифицировать
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            authRequest.getUsername(),
                            authRequest.getPassword()
                    )
            );

            // Успешная аутентификация - сбрасываем счетчик попыток
            if (user != null) {
                user.resetFailedAttempts();
                userRepository.save(user);
                log.info("Successful login for user: {}", authRequest.getUsername());
            }

            // Генерируем JWT токен
            UserDetails userDetails = userDetailsService.loadUserByUsername(authRequest.getUsername());
            String token = jwtUtils.generateToken(userDetails);

            // Генерируем refresh token
            String refreshToken = jwtUtils.generateRefreshToken(new HashMap<>(), userDetails);

            // Логируем успешный вход
            log.info("JWT token generated for user: {}", authRequest.getUsername());

            return ResponseEntity.ok(new AuthResponse(token, refreshToken));

        } catch (BadCredentialsException e) {
            // Неудачная аутентификация - увеличиваем счетчик
            log.warn("Failed login attempt for user: {}", authRequest.getUsername());

            User user = userRepository.findByUsername(authRequest.getUsername())
                    .orElse(null);

            if (user != null) {
                user.incrementFailedAttempts();
                userRepository.save(user);

                int remainingAttempts = 5 - user.getFailedLoginAttempts();
                log.warn("User {} now has {} failed attempts. Remaining: {}",
                        authRequest.getUsername(), user.getFailedLoginAttempts(), remainingAttempts);

                if (user.getFailedLoginAttempts() >= 5) {
                    log.warn("Account locked for user: {}", authRequest.getUsername());
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body(Map.of(
                                    "error", "Account has been locked due to too many failed attempts",
                                    "remainingAttempts", 0
                            ));
                }

                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of(
                                "error", "Invalid credentials",
                                "remainingAttempts", remainingAttempts
                        ));
            }

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid credentials"));

        } catch (LockedException e) {
            log.warn("Login attempt on locked account: {}", authRequest.getUsername());
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Account is locked"));
        } catch (Exception e) {
            log.error("Unexpected error during login: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Internal server error"));
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestHeader("Authorization") String refreshToken) {
        try {
            if (refreshToken != null && refreshToken.startsWith("Bearer ")) {
                refreshToken = refreshToken.substring(7);
                String username = jwtUtils.extractUsername(refreshToken);

                if (username != null) {
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                    if (jwtUtils.isTokenValid(refreshToken, userDetails)) {
                        String newToken = jwtUtils.generateToken(userDetails);
                        return ResponseEntity.ok(Map.of("token", newToken));
                    }
                }
            }
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid refresh token"));
        } catch (Exception e) {
            log.error("Error refreshing token: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid refresh token"));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader("Authorization") String token) {
        // Здесь можно добавить токен в черный список, если нужно
        log.info("User logged out");
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }
}
