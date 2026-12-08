package com.gym.management.modules.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "用户名不能为空")
        @Pattern(regexp = "^[A-Za-z0-9_]{4,20}$", message = "用户名应为4至20位字母、数字或下划线")
        String username,

        @NotBlank(message = "密码不能为空")
        @Size(min = 8, max = 64, message = "密码长度应为8至64位")
        String password,

        @NotBlank(message = "姓名不能为空")
        @Size(min = 2, max = 20, message = "姓名长度应为2至20位")
        String realName,

        @NotBlank(message = "手机号不能为空")
        @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
        String phone,

        @NotBlank(message = "住址不能为空")
        @Size(max = 200, message = "住址不能超过200字")
        String address
) {
}
