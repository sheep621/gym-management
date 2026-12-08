package com.gym.management.modules.feedback.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FeedbackReplyRequest(
        @NotBlank(message = "回复内容不能为空")
        @Size(max = 500, message = "回复内容不能超过500字")
        String reply) {
}
