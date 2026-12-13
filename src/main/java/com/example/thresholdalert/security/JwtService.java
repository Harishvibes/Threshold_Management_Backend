package com.example.thresholdalert.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;
import java.util.Map;

@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long accessExpirationMs;
    private final long refreshExpirationMs;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.access-expiration-ms}") long accessExpirationMs,
            @Value("${app.jwt.refresh-expiration-ms}") long refreshExpirationMs) {
        byte[] keyBytes = resolveKeyBytes(secret);
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.accessExpirationMs = accessExpirationMs;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    private byte[] resolveKeyBytes(String secret) {
        try {
            byte[] decoded = Base64.getDecoder().decode(secret);
            if (decoded.length >= 32) {
                return decoded;
            }
        } catch (IllegalArgumentException ignored) {
            // Fall back to raw UTF-8 secret bytes if not Base64-encoded
        }
        return secret.getBytes(StandardCharsets.UTF_8);
    }

    public String generateAccessToken(CustomUserDetailsService.UserPrincipal user) {
        return generateToken(user, "ACCESS", accessExpirationMs);
    }

    public String generateRefreshToken(CustomUserDetailsService.UserPrincipal user) {
        return generateToken(user, "REFRESH", refreshExpirationMs);
    }

    private String generateToken(CustomUserDetailsService.UserPrincipal user, String type, long lifetimeMs) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .claims(Map.of(
                        "type", type,
                        "userId", user.getId(),
                        "role", user.getRole().name()
                ))
                .subject(user.getUsername())
                .issuedAt(new Date(now))
                .expiration(new Date(now + lifetimeMs))
                .signWith(signingKey)
                .compact();
    }

    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractUsername(String token) {
        return parse(token).getSubject();
    }

    public String extractUserId(String token) {
        return parse(token).get("userId", String.class);
    }

    public boolean isValid(String token, CustomUserDetailsService.UserPrincipal user, String expectedType) {
        Claims claims = parse(token);
        String tokenUserId = claims.get("userId", String.class);
        return user.getUsername().equals(claims.getSubject())
                && (tokenUserId == null || user.getId().equals(tokenUserId))
                && expectedType.equals(claims.get("type", String.class))
                && claims.getExpiration() != null
                && claims.getExpiration().after(new Date());
    }

    public long getAccessExpirationSeconds() {
        return accessExpirationMs / 1000;
    }
}
