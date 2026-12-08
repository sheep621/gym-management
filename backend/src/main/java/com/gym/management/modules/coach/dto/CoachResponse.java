package com.gym.management.modules.coach.dto;

public record CoachResponse(Long userId, String username, String realName, String phone,
                            String specialty, String bio) {
}

