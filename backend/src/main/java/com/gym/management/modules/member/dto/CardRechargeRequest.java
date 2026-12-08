package com.gym.management.modules.member.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CardRechargeRequest(
        @NotNull(message = "充值金额不能为空")
        @DecimalMin(value = "1.00", message = "充值金额不能小于1元")
        @DecimalMax(value = "100000.00", message = "单次充值金额不能超过100000元")
        BigDecimal amount) {
}
