package com.gym.management.modules.member.dto;

import com.gym.management.modules.member.domain.Gender;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdateMemberProfileRequest(
        String realName,
        @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确") String phone,
        @Size(max = 200, message = "住址不能超过200字") String address,
        Gender gender,
        LocalDate birthday,
        @DecimalMin(value = "50.0", message = "身高应不小于50厘米")
        @DecimalMax(value = "250.0", message = "身高应不大于250厘米") BigDecimal height,
        @DecimalMin(value = "20.0", message = "体重应不小于20千克")
        @DecimalMax(value = "300.0", message = "体重应不大于300千克") BigDecimal weight
) {
}
