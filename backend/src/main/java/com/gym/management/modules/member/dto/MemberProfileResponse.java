package com.gym.management.modules.member.dto;

import com.gym.management.modules.member.domain.Gender;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MemberProfileResponse(Long userId, String username, String realName, String phone, String address,
                                    Gender gender, LocalDate birthday, BigDecimal height,
                                    BigDecimal weight) {
}
