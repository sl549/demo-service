package com.demo.inmar.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", "testSecretKeyForJWTTestingPurposesOnly1234");
        ReflectionTestUtils.setField(jwtUtil, "expirationMs", 86400000L);
    }

    private UserDetails buildUser(String username) {
        return new User(username, "password", List.of(new SimpleGrantedAuthority("ROLE_USER")));
    }

    @Nested
    @DisplayName("generateToken")
    class GenerateToken {

        @Test
        @DisplayName("should return a non-null token")
        void shouldReturnNonNullToken() {
            String token = jwtUtil.generateToken(buildUser("alice"));
            assertThat(token).isNotNull().isNotBlank();
        }

        @Test
        @DisplayName("should return a token with three JWT segments")
        void shouldReturnWellFormedToken() {
            String token = jwtUtil.generateToken(buildUser("alice"));
            assertThat(token.split("\\.")).hasSize(3);
        }
    }

    @Nested
    @DisplayName("extractUsername")
    class ExtractUsername {

        @Test
        @DisplayName("should extract the correct username from token")
        void shouldExtractUsername() {
            String token = jwtUtil.generateToken(buildUser("alice"));
            assertThat(jwtUtil.extractUsername(token)).isEqualTo("alice");
        }
    }

    @Nested
    @DisplayName("isTokenValid")
    class IsTokenValid {

        @Test
        @DisplayName("should return true for a freshly generated token")
        void shouldReturnTrueForValidToken() {
            UserDetails user = buildUser("alice");
            String token = jwtUtil.generateToken(user);
            assertThat(jwtUtil.isTokenValid(token, user)).isTrue();
        }

        @Test
        @DisplayName("should return false when username does not match")
        void shouldReturnFalseForWrongUser() {
            String token = jwtUtil.generateToken(buildUser("alice"));
            assertThat(jwtUtil.isTokenValid(token, buildUser("bob"))).isFalse();
        }

        @Test
        @DisplayName("should return false for an expired token")
        void shouldReturnFalseForExpiredToken() {
            ReflectionTestUtils.setField(jwtUtil, "expirationMs", -1000L);
            UserDetails user = buildUser("alice");
            String token = jwtUtil.generateToken(user);

            ReflectionTestUtils.setField(jwtUtil, "expirationMs", 86400000L);
            assertThat(jwtUtil.isTokenValid(token, user)).isFalse();
        }

        @Test
        @DisplayName("should throw when token is malformed")
        void shouldThrowForMalformedToken() {
            assertThatThrownBy(() -> jwtUtil.extractUsername("not.a.valid.token"))
                    .isInstanceOf(Exception.class);
        }
    }
}
