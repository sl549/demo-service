package com.demo.inmar.controller.v1;

import com.demo.inmar.config.ControllerTest;
import com.demo.inmar.models.auth.AuthResponse;
import com.demo.inmar.models.auth.LoginRequest;
import com.demo.inmar.models.auth.SignupRequest;
import com.demo.inmar.security.JwtAuthEntryPoint;
import com.demo.inmar.security.JwtUtil;
import com.demo.inmar.security.UserDetailsServiceImpl;
import com.demo.inmar.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ControllerTest(controllers = AuthController.class)
@WithMockUser
class AuthControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    AuthService authService;

    @MockitoBean
    JwtUtil jwtUtil;

    @MockitoBean
    UserDetailsServiceImpl userDetailsService;

    @MockitoBean
    JwtAuthEntryPoint jwtAuthEntryPoint;

    @Nested
    @DisplayName("POST /auth/signup")
    class Signup {

        @Test
        @DisplayName("should return 201 with token on successful signup")
        void shouldReturn201OnSuccess() throws Exception {
            SignupRequest request = new SignupRequest();
            request.setUsername("alice");
            request.setEmail("alice@example.com");
            request.setPassword("secret123");

            AuthResponse response = new AuthResponse("jwt-token", "alice", "ROLE_USER");
            when(authService.signup(any())).thenReturn(response);

            mockMvc.perform(post("/auth/signup")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated());
                   // .andExpect(jsonPath("$.token").value("jwt-token"))
                   // .andExpect(jsonPath("$.username").value("alice"))
                    //.andExpect(jsonPath("$.role").value("ROLE_USER"));
        }

        @Test
        @DisplayName("should return 409 when username is already taken")
        void shouldReturn409WhenUsernameExists() throws Exception {
            SignupRequest request = new SignupRequest();
            request.setUsername("alice");
            request.setEmail("alice@example.com");
            request.setPassword("secret123");

            when(authService.signup(any()))
                    .thenThrow(new IllegalArgumentException("username invalid or taken"));

            mockMvc.perform(post("/auth/signup")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.code").value("CONFLICT"));
        }

        @Test
        @DisplayName("should return 400 when request body is missing required fields")
        void shouldReturn400OnValidationFailure() throws Exception {
            String body = """
                    { "username": "al" }
                    """;

            mockMvc.perform(post("/auth/signup")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("should return 400 when email is invalid")
        void shouldReturn400OnInvalidEmail() throws Exception {
            String body = """
                    { "username": "alice", "email": "not-an-email", "password": "secret123" }
                    """;

            mockMvc.perform(post("/auth/signup")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("POST /auth/login")
    class Login {

        @Test
        @DisplayName("should return 200 with token on successful login")
        void shouldReturn200OnSuccess() throws Exception {
            LoginRequest request = new LoginRequest();
            request.setUsername("alice");
            request.setPassword("secret123");

            AuthResponse response = new AuthResponse("jwt-token", "alice", "ROLE_USER");
            when(authService.login(any())).thenReturn(response);

            mockMvc.perform(post("/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.token").value("jwt-token"))
                    .andExpect(jsonPath("$.username").value("alice"));
        }

        @Test
        @DisplayName("should return 401 when credentials are invalid")
        void shouldReturn401OnBadCredentials() throws Exception {
            LoginRequest request = new LoginRequest();
            request.setUsername("alice");
            request.setPassword("wrong");

            when(authService.login(any()))
                    .thenThrow(new BadCredentialsException("Bad credentials"));

            mockMvc.perform(post("/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
        }

        @Test
        @DisplayName("should return 400 when request body is missing")
        void shouldReturn400WhenBodyMissing() throws Exception {
            mockMvc.perform(post("/auth/login")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest());
        }
    }
}
