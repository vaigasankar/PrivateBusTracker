package com.privatebustracker.service;

import java.security.Key;
import java.util.Date;

import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    private static final String SECRET_KEY =
            "PrivateBusTrackerSecretKey2026SecureKeyForJWT123456789";

    private final Key key = Keys.hmacShaKeyFor(
            SECRET_KEY.getBytes(java.nio.charset.StandardCharsets.UTF_8));

    private final long expirationTime = 1000 * 60 * 60 * 10;

    public String generateToken(String username, String role, Long busId) {

        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .claim("busId", busId)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expirationTime))
                .signWith(key)
                .compact();
    }

    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    public String extractRole(String token) {
        return extractAllClaims(token).get("role", String.class);
    }

    public Long extractBusId(String token) {
        return extractAllClaims(token).get("busId", Long.class);
    }

    public boolean isTokenValid(String token, String username) {

        final String extractedUsername = extractUsername(token);

        return extractedUsername.equals(username)
                && extractAllClaims(token).getExpiration().after(new Date());
    }

    private Claims extractAllClaims(String token) {

        return Jwts.parser()
                .verifyWith((javax.crypto.SecretKey) key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}