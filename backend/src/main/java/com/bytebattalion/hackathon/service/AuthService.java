package com.bytebattalion.hackathon.service;

import com.bytebattalion.hackathon.dto.request.LoginRequest;
import com.bytebattalion.hackathon.dto.request.RegisterRequest;
import com.bytebattalion.hackathon.dto.response.AuthResponse;
import com.bytebattalion.hackathon.dto.response.UserResponse;
import com.bytebattalion.hackathon.entity.User;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    UserResponse getCurrentUser(User user);
}
