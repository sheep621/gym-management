package com.gym.management.modules.member.dto;

import jakarta.validation.constraints.NotNull;

public record IssueCardRequest(@NotNull(message = "会员卡类型不能为空") Long cardTypeId) {
}

