package com.gym.management.modules.course.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CreateScheduleRequest(
        @NotNull(message = "课程不能为空") Long courseId,
        @NotBlank(message = "教练账号不能为空") String coachUsername,
        @NotNull(message = "开始时间不能为空") @Future(message = "开始时间必须晚于当前时间") LocalDateTime startAt,
        @NotNull(message = "结束时间不能为空") LocalDateTime endAt,
        @NotBlank(message = "上课地点不能为空") String location,
        @Min(value = 1, message = "课程人数必须大于0") Integer capacity
) {
}

