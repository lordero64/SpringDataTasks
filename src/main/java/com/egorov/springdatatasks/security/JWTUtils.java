package com.egorov.springdatatasks.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;


@Component
public class JWTUtils {
    private final SecretKey secretKey;

    private static final long EXPIRATION_TIME = 86400000; // 24 часа
    private static final long REFRESH_EXPIRATION_TIME = 604800000; // 7 дней

    public JWTUtils(@Value("${jwt.secret}") String secretString) {
        // Строка, используемая для создания секретного ключа
        byte[] keyBytes = secretString.getBytes(StandardCharsets.UTF_8);
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
    }


    //Базовый метод генерации токенов
    private String generateToken(Map<String, Object> claims, UserDetails userDetails){
        return Jwts.builder().claims(claims).subject(userDetails.getUsername())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(secretKey).compact();
    }

    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();

        // Добавляем роли в токен
        claims.put("roles", userDetails.getAuthorities());
        claims.put("username", userDetails.getUsername());

        // Проверяем, есть ли дополнительные поля (кастомные)
        if (userDetails instanceof com.egorov.springdatatasks.entity.User) {
            com.egorov.springdatatasks.entity.User user = (com.egorov.springdatatasks.entity.User) userDetails;
            claims.put("userId", user.getId());
            claims.put("email", user.getEmail());
            claims.put("role", user.getRole());
        }
        return generateToken(claims, userDetails);
    }

    public String generateRefreshToken(HashMap<String, Object> claims, UserDetails userDetails){
        return Jwts.builder()
                .claims(claims)
                .subject(userDetails.getUsername())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + REFRESH_EXPIRATION_TIME))
                .signWith(secretKey)
                .compact();
    }

    /**
     * Извлечение всех claims из токена
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Метод для извлечения конкретного claim из токена
     */
    private <T> T extractClaims(String token, Function<Claims, T> claimsTFunction) {
        final Claims claims = extractAllClaims(token);
        return claimsTFunction.apply(claims);
    }

    /**
     * Метод для извлечения имени пользователя из токена
     */
    public String extractUsername(String token) {
        return extractClaims(token, Claims::getSubject);
    }

    /**
     * Проверка валидности токена
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    /**
     * Проверка, истек ли токен
     */
    private boolean isTokenExpired(String token) {
        return extractClaims(token, Claims::getExpiration).before(new Date());
    }

    /**
     * Получение времени истечения токена
     */
    public Date getExpirationDate(String token) {
        return extractClaims(token, Claims::getExpiration);
    }

    /**
     * Получение роли из токена
     */
    public String getRoleFromToken(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("role", String.class);
    }
}
