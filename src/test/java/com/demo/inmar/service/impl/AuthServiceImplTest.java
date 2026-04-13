package com.demo.inmar.service.impl;

import com.demo.inmar.config.ServiceTest;
import com.demo.inmar.models.auth.AuthResponse;
import com.demo.inmar.models.auth.LoginRequest;
import com.demo.inmar.models.auth.SignupRequest;
import com.demo.inmar.models.entity.UserEntity;
import com.demo.inmar.repository.UserRepository;
import com.demo.inmar.security.JwtUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ServiceTest
class AuthServiceImplTest {

    @Mock
    UserRepository userRepository;
    @Mock
    JwtUtil jwtUtil;
    @Mock
    PasswordEncoder passwordEncoder;
    @Mock
    AuthenticationManager authenticationManager;
    @Mock
    UserDetailsService userDetailsService;

    @InjectMocks
    AuthServiceImpl authService;

    private SignupRequest buildSignupRequest() {
        SignupRequest req = new SignupRequest();
        req.setUsername("alice");
        req.setEmail("alice@example.com");
        req.setPassword("secret123");
        return req;
    }

    private UserDetails buildUserDetails(String username) {
        return new User(username, "hashed", List.of(new SimpleGrantedAuthority("ROLE_USER")));
    }

    @Nested
    @DisplayName("signup")
    class Signup {

        @Test
        @DisplayName("should return token when signup succeeds")
        void shouldReturnTokenOnSuccess() {
            when(userRepository.existsByUsername("alice")).thenReturn(false);
            when(userRepository.existsByEmail("alice@example.com")).thenReturn(false);
            when(passwordEncoder.encode(any())).thenReturn("hashed");
            when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            when(userDetailsService.loadUserByUsername("alice")).thenReturn(buildUserDetails("alice"));
            when(jwtUtil.generateToken(any())).thenReturn("jwt-token");

            AuthResponse response = authService.signup(buildSignupRequest());

            assertThat(response.getToken()).isEqualTo("jwt-token");
            assertThat(response.getUsername()).isEqualTo("alice");
            assertThat(response.getRole()).isEqualTo("ROLE_USER");
            verify(userRepository).save(any());
        }

        @Test
        @DisplayName("should throw when username is already taken")
        void shouldThrowWhenUsernameExists() {
            when(userRepository.existsByUsername("alice")).thenReturn(true);

            assertThatThrownBy(() -> authService.signup(buildSignupRequest()))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("username");

            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("should throw when email is already registered")
        void shouldThrowWhenEmailExists() {
            when(userRepository.existsByUsername("alice")).thenReturn(false);
            when(userRepository.existsByEmail("alice@example.com")).thenReturn(true);

            assertThatThrownBy(() -> authService.signup(buildSignupRequest()))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("email");

            verify(userRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("login")
    class Login {

        @Test
        @DisplayName("should return token when credentials are valid")
        void shouldReturnTokenOnSuccess() {
            LoginRequest req = new LoginRequest();
            req.setUsername("alice");
            req.setPassword("secret123");

            UserEntity userEntity = new UserEntity();
            userEntity.setUsername("alice");
            userEntity.setRole("ROLE_USER");

            when(authenticationManager.authenticate(any())).thenReturn(
                    new UsernamePasswordAuthenticationToken("alice", "secret123"));
            when(userDetailsService.loadUserByUsername("alice")).thenReturn(buildUserDetails("alice"));
            when(jwtUtil.generateToken(any())).thenReturn("jwt-token");
            when(userRepository.findByUsername("alice")).thenReturn(Optional.of(userEntity));

            AuthResponse response = authService.login(req);

            assertThat(response.getToken()).isEqualTo("jwt-token");
            assertThat(response.getUsername()).isEqualTo("alice");
        }

        @Test
        @DisplayName("should throw BadCredentialsException when credentials are invalid")
        void shouldThrowOnBadCredentials() {
            LoginRequest req = new LoginRequest();
            req.setUsername("alice");
            req.setPassword("wrong");

            when(authenticationManager.authenticate(any()))
                    .thenThrow(new BadCredentialsException("Bad credentials"));

            assertThatThrownBy(() -> authService.login(req))
                    .isInstanceOf(BadCredentialsException.class);
        }
    }
}
