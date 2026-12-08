package com.gym.management.modules.feedback.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FeedbackCreateRequest(
        @Min(value = 1, message = "评分不能低于1分")
        @Max(value = 5, message = "评分不能高于5分")
        Integer rating,
        @NotBlank(message = "评价内容不能为空")
        @Size(max = 500, message = "评价内容不能超过500字")
        String content) {
}
