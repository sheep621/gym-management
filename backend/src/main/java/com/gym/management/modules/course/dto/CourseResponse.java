package com.gym.management.modules.course.dto;

public record CourseResponse(Long id, String name, String category, String description,
                             Integer durationMinutes, Integer capacity, boolean active) {
}

