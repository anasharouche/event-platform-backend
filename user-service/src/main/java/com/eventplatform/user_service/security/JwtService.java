package com.eventplatform.user_service.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {

    // Clé secrète (minimum 32 chars)
    private static final String SECRET_KEY =
            "super-secret-key-should-be-very-long-1234567890";

    // JJWT 0.12.x exige un SecretKey (javax.crypto.SecretKey)
    private final SecretKey key = Keys.hmacShaKeyFor(SECRET_KEY.getBytes());

    private static final long EXPIRATION_MS = 1000 * 60 * 60; // 1h

    // -------------------------------
    //       GENERATE TOKEN
    // -------------------------------
    public String generateToken(String subject, Map<String, Object> extraClaims) {

        return Jwts.builder()
                .claims(extraClaims)
                .subject(subject)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION_MS))
                .signWith(key) // HS256 automatically selected based on key size
                .compact();
    }

    // -------------------------------
    //       EXTRACT USERNAME
    // -------------------------------
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // -------------------------------
    //       EXTRACT ANY CLAIM
    // -------------------------------
    public <T> T extractClaim(String token, Function<Claims, T> resolver) {
        Claims claims = Jwts.parser()
                .verifyWith(key)   // ✔ NEW API 0.12.x
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return resolver.apply(claims);
    }

    // -------------------------------
    //       TOKEN VALIDATION
    // -------------------------------
    public boolean isTokenValid(String token, String username) {
        return username.equals(extractUsername(token)) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
}
