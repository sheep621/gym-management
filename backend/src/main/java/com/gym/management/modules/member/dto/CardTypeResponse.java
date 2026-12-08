package com.gym.management.modules.member.dto;

import java.math.BigDecimal;

public record CardTypeResponse(Long id, String name, BigDecimal price, Integer durationDays,
                               String description, boolean active) {
}

