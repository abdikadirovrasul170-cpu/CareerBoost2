package kz.careerboost.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class JwtServiceTest {

    @Test
    void shouldGenerateToken() {
        JwtService jwtService = new JwtService();
        String token = jwtService.generateToken("test@gmail.com");

        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    void shouldExtractUsernameFromToken() {
        JwtService jwtService = new JwtService();
        String token = jwtService.generateToken("test@gmail.com");

        assertEquals(
                "test@gmail.com",
                jwtService.extractUsername(token)
        );
    }

    @Test
    void generatedTokenShouldBeValid() {
        JwtService jwtService = new JwtService();
        String token = jwtService.generateToken("test@gmail.com");

        assertEquals(
                "test@gmail.com",
                jwtService.extractUsername(token)
        );
    }
}
