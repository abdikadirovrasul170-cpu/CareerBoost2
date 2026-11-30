
package kz.careerboost.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey key = Keys.hmacShaKeyFor(
            "CareerBoostSecretKeyForJwtTokenMustBeAtLeast32Chars!"
                    .getBytes(StandardCharsets.UTF_8)
    );

    public String generate(String email) {

        long now = System.currentTimeMillis();

        return Jwts.builder()
                .subject(email)
                .issuedAt(new Date(now))
                .expiration(new Date(now + 86400000))
                .signWith(key)
                .compact();
    }

    public String generateToken(String email) {
        return generate(email);
    }

    public String extractEmail(String token) {

        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    public String extractUsername(String token) {
        return extractEmail(token);
    }

    public boolean isValid(String token) {

        try {
            extractEmail(token);
            return true;
        } catch (RuntimeException ex) {
            return false;
        }
    }
}

