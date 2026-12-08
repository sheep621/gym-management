package com.gym.management.modules.course.dto;

import com.gym.management.modules.course.domain.ScheduleStatus;

import java.time.LocalDateTime;

public record CoachCourseResponse(
        Long scheduleId,
        Long courseId,
        String courseName,
        String category,
        LocalDateTime startAt,
        LocalDateTime endAt,
        String location,
        Integer capacity,
        ScheduleStatus status,
        String phase,
        long bookedCount,
        long attendedCount) {
}
