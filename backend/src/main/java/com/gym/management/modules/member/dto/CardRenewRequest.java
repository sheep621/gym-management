package com.gym.management.modules.member.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CardRenewRequest(
        @NotNull(message = "续费天数不能为空")
        @Min(value = 1, message = "续费天数不能小于1天")
        @Max(value = 1095, message = "单次续费不能超过1095天")
        Integer days) {
}
