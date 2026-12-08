package com.gym.management.modules.member.dto;

import com.gym.management.modules.member.domain.Gender;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record AdminMemberResponse(
        Long id,
        String username,
        String realName,
        String phone,
        String address,
        Gender gender,
        LocalDate birthday,
        BigDecimal height,
        BigDecimal weight,
        List<MemberCardResponse> cards) {
}
