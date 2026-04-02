package com.icesi.activity.service;

import com.icesi.activity.dto.LoginRequest;
import com.icesi.activity.dto.RegisterRequest;
import com.icesi.activity.dto.AuthResponse;

public interface IAuthService {

    AuthResponse login(LoginRequest loginRequest);

    AuthResponse register(RegisterRequest registerRequest);

    void logout(String email);

    boolean isAuthenticated(String email);
}