package com.company.attendance.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * JWT 工具类单元测试
 */
class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", "myTestSecretKeyForJwtTokenGeneration12345678");
        ReflectionTestUtils.setField(jwtUtil, "expiration", 3600000L); // 1 hour
    }

    @Test
    void generateToken_ShouldCreateValidToken() {
        String token = jwtUtil.generateToken("admin", "ADMIN");
        assertThat(token).isNotNull().isNotEmpty();
    }

    @Test
    void validateToken_WithValidToken_ShouldReturnTrue() {
        String token = jwtUtil.generateToken("admin", "ADMIN");
        assertThat(jwtUtil.validateToken(token)).isTrue();
    }

    @Test
    void validateToken_WithInvalidToken_ShouldReturnFalse() {
        assertThat(jwtUtil.validateToken("invalid.token.here")).isFalse();
    }

    @Test
    void getUsernameFromToken_ShouldReturnCorrectUsername() {
        String token = jwtUtil.generateToken("testuser", "USER");
        assertThat(jwtUtil.getUsernameFromToken(token)).isEqualTo("testuser");
    }

    @Test
    void getRoleFromToken_ShouldReturnCorrectRole() {
        String token = jwtUtil.generateToken("admin", "ADMIN");
        List<String> roles = jwtUtil.getRoleFromToken(token);
        assertThat(roles).contains("ADMIN");
    }

    @Test
    void fullFlow_GenerateAndParse() {
        String token = jwtUtil.generateToken("employee", "USER");
        assertThat(jwtUtil.validateToken(token)).isTrue();
        assertThat(jwtUtil.getUsernameFromToken(token)).isEqualTo("employee");
        assertThat(jwtUtil.getRoleFromToken(token)).contains("USER");
    }
}
