package com.example.demo.model;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    private static final String SECRET_KEY = "my_super_secret_key_that_should_be_at_least_32_chars";
    private static final long EXPIRATION_TIME = 86400000; // 1 jour en ms

    private final Key key = Keys.hmacShaKeyFor(SECRET_KEY.getBytes());

    // Générer le token
    public String generateToken(String email) {
        return Jwts.builder()
                .setSubject(email)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    // Extraire le mail du token
    public String extractUsername(String token) {
        try {
            return parseClaims(token).getSubject();
        } catch (JwtException ex) {
            return null;
        }
    }

    public boolean validateToken(String token, String email) {
        try {
            Claims claims = parseClaims(token);
            return email.equals(claims.getSubject()) && !claims.getExpiration().before(new Date());
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    private Claims parseClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
