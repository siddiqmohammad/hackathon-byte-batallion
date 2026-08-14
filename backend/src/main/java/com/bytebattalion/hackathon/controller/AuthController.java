package com.bytebattalion.hackathon.controller;

import com.bytebattalion.hackathon.dto.request.LoginRequest;
import com.bytebattalion.hackathon.dto.request.RegisterRequest;
import com.bytebattalion.hackathon.dto.response.AuthResponse;
import com.bytebattalion.hackathon.dto.response.UserResponse;
import com.bytebattalion.hackathon.entity.User;
import com.bytebattalion.hackathon.security.SecurityUser;
import com.bytebattalion.hackathon.service.AuthService;
import com.bytebattalion.hackathon.util.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Registration, login and current user APIs")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.success("User registered successfully", authService.register(request));
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success("Login successful", authService.login(request));
    }

    @GetMapping("/me")
    public ApiResponse<UserResponse> me(@AuthenticationPrincipal SecurityUser securityUser) {
        User user = securityUser.getUser();
        return ApiResponse.success("Current user fetched successfully", authService.getCurrentUser(user));
    }
}
