package com.example.campusnotice.util;

import com.example.campusnotice.common.Result;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class JwtUtilTest {

    @Autowired
    private JwtUtil jwtUtil;

    @Test
    void testGenerateAndParseToken() {
        String token = jwtUtil.generateToken(1, "2024001", 1);
        assertNotNull(token);
        assertFalse(token.isEmpty());

        Integer userId = jwtUtil.getUserIdFromToken(token);
        assertEquals(1, userId);

        String stuNo = jwtUtil.getStuNoFromToken(token);
        assertEquals("2024001", stuNo);

        Integer role = jwtUtil.getRoleFromToken(token);
        assertEquals(1, role);
    }

    @Test
    void testValidateToken() {
        String token = jwtUtil.generateToken(2, "2024002", 0);
        assertTrue(jwtUtil.validateToken(token));
        assertFalse(jwtUtil.validateToken("invalid-token"));
        assertFalse(jwtUtil.validateToken(""));
        assertFalse(jwtUtil.validateToken(null));
    }
}
