package com.gym.management.modules.auth.controller;

import com.gym.management.common.api.ApiResponse;
import com.gym.management.modules.auth.dto.AuthResponse;
import com.gym.management.modules.auth.dto.LoginRequest;
import com.gym.management.modules.auth.dto.RegisterRequest;
import com.gym.management.modules.auth.dto.UserResponse;
import com.gym.management.modules.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ApiResponse<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.success("注册成功", authService.register(request));
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success("登录成功", authService.login(request));
    }
}

