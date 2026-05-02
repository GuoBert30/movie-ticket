package com.movie;

import com.movie.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class JwtUtilTest {

    @Test
    public void testGenerateToken() {
        String token = JwtUtil.generateToken(1L, "testuser", "USER");
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    public void testParseToken() {
        String token = JwtUtil.generateToken(1L, "testuser", "USER");
        Long userId = JwtUtil.getUserIdFromToken(token);
        assertEquals(1L, userId);
    }

    @Test
    public void testValidateToken() {
        String token = JwtUtil.generateToken(1L, "testuser", "USER");
        assertTrue(JwtUtil.validateToken(token, "testuser"));
    }

    @Test
    public void testInvalidToken() {
        String invalidToken = "invalid.token.string";
        assertFalse(JwtUtil.validateToken(invalidToken, "testuser"));
    }
}
