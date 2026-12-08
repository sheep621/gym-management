package com.gym.management.modules.coach.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateCoachRequest(
        @NotBlank(message = "教练账号不能为空")
        @Pattern(regexp = "^[A-Za-z0-9_]{4,20}$", message = "账号应为4至20位字母、数字或下划线") String username,
        @NotBlank(message = "初始密码不能为空") @Size(min = 8, max = 64, message = "密码长度应为8至64位") String password,
        @NotBlank(message = "教练姓名不能为空") String realName,
        String phone,
        String specialty,
        String bio
) {
}

