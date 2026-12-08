package com.gym.management.modules.course.dto;

import com.gym.management.modules.course.domain.ScheduleStatus;

import java.time.LocalDateTime;

public record ScheduleResponse(Long id, Long courseId, String courseName, String coachUsername,
                               String coachName, LocalDateTime startAt, LocalDateTime endAt,
                               String location, Integer capacity, ScheduleStatus status) {
}

