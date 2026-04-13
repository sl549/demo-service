package com.demo.inmar.service;

import com.demo.inmar.models.auth.AuthResponse;
import com.demo.inmar.models.auth.LoginRequest;
import com.demo.inmar.models.auth.SignupRequest;

public interface AuthService {

    AuthResponse signup(SignupRequest request);

    AuthResponse login(LoginRequest request);
}
