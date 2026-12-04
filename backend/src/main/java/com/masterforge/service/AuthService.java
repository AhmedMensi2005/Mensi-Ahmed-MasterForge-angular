package com.masterforge.service;

import com.masterforge.dto.request.LoginRequest;
import com.masterforge.dto.request.RegisterRequest;
import com.masterforge.dto.response.AuthResponse;
import com.masterforge.dto.response.UserResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    UserResponse currentUser(String email);
}
