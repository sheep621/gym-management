package com.gym.management.modules.member.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CardTypeRequest(
        @NotBlank(message = "会员卡名称不能为空") String name,
        @NotNull(message = "价格不能为空") @DecimalMin(value = "0.0", inclusive = false, message = "价格必须大于0") BigDecimal price,
        @NotNull(message = "有效天数不能为空") @Min(value = 1, message = "有效天数必须大于0") Integer durationDays,
        String description
) {
}

