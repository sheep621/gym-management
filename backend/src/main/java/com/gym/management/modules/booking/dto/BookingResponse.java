package com.gym.management.modules.booking.dto;

import com.gym.management.modules.booking.domain.BookingStatus;

import java.time.LocalDateTime;

public record BookingResponse(Long id, Long scheduleId, String courseName, String memberUsername,
                              String memberName, String memberPhone, String coachUsername, String coachName,
                              LocalDateTime startAt, LocalDateTime endAt,
                              String location, BookingStatus status, LocalDateTime bookedAt,
                              LocalDateTime checkedInAt) {
}
