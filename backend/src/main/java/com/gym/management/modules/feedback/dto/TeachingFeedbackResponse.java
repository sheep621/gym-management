package com.gym.management.modules.feedback.dto;

import java.time.LocalDateTime;

public record TeachingFeedbackResponse(
        Long id,
        Long bookingId,
        Long scheduleId,
        String courseName,
        String memberUsername,
        String memberName,
        String coachUsername,
        String coachName,
        Integer rating,
        String content,
        String coachReply,
        LocalDateTime createdAt,
        LocalDateTime repliedAt) {
}
