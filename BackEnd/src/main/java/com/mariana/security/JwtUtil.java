package com.mariana.security;

import io.jsonwebtoken.*;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Component
public class JwtUtil {

    private static final String SECRET_KEY = "supersecretkeysupersecretkeysupersecretkey"; // минимум 32 символа
    private static final long EXPIRATION_TIME = 1000 * 60 * 60; // 1 час

    // Генерация токена с ролями
    public String generateToken(String username, List<String> roles) {
        String rolesStr = String.join(",", roles);
        return Jwts.builder()
                .setSubject(username)
                .claim("roles", rolesStr)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY.getBytes())
                .compact();
    }

    // Получение username
    public String getUsername(String token) {
        return parseClaims(token).getSubject();
    }

    // Получение ролей
    public List<String> getRoles(String token) {
        String rolesStr = (String) parseClaims(token).get("roles");
        return Arrays.asList(rolesStr.split(","));
    }

    // Проверка валидности токена
    public boolean validateToken(String token) {
        try {
            Claims claims = parseClaims(token);
            return !claims.getExpiration().before(new Date());
        } catch (Exception e) {
            return false;
        }
    }

    // Вытаскиваем claims
    private Claims parseClaims(String token) {
        return Jwts.parser()
                .setSigningKey(SECRET_KEY.getBytes())
                .parseClaimsJws(token)
                .getBody();
    }
}
