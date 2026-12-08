package com.gym.management.modules.auth.dto;

public record AuthResponse(Long userId, String username, String role, String token, String tokenType) {
}

