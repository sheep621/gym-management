package com.gym.management.modules.booking.dto;

import jakarta.validation.constraints.NotNull;

public record AttendanceRequest(@NotNull(message = "签到状态不能为空") Boolean attended) {
}

