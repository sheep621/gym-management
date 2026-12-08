package com.gym.management.modules.course.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateCourseRequest(
        @NotBlank(message = "课程名称不能为空") String name,
        @NotBlank(message = "课程分类不能为空") String category,
        String description,
        @NotNull(message = "课程时长不能为空") @Min(value = 10, message = "课程时长至少10分钟") Integer durationMinutes,
        @NotNull(message = "课程人数不能为空") @Min(value = 1, message = "课程人数必须大于0") Integer capacity
) {
}

