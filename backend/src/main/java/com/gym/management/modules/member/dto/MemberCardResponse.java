package com.gym.management.modules.member.dto;

import com.gym.management.modules.member.domain.CardStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MemberCardResponse(Long id, Long cardTypeId, String cardTypeName, BigDecimal price,
                                 LocalDate startDate, LocalDate endDate, CardStatus status,
                                 BigDecimal balance) {
}
