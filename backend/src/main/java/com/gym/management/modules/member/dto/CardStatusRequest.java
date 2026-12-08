package com.gym.management.modules.member.dto;

import com.gym.management.modules.member.domain.CardStatus;
import jakarta.validation.constraints.NotNull;

public record CardStatusRequest(@NotNull(message = "会员卡状态不能为空") CardStatus status) {
}
