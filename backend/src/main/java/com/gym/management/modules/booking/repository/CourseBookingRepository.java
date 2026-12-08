package com.gym.management.modules.booking.repository;

import com.gym.management.modules.booking.domain.BookingStatus;
import com.gym.management.modules.booking.domain.CourseBooking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;

public interface CourseBookingRepository extends JpaRepository<CourseBooking, Long> {
    Optional<CourseBooking> findByScheduleIdAndMemberId(Long scheduleId, Long memberId);
    long countByScheduleIdAndStatusIn(Long scheduleId, Collection<BookingStatus> statuses);
    List<CourseBooking> findByMemberIdOrderByBookedAtDesc(Long memberId);
    List<CourseBooking> findAllByOrderByBookedAtDesc();
    List<CourseBooking> findByScheduleIdAndStatusInOrderByBookedAtAsc(Long scheduleId,
                                                                      Collection<BookingStatus> statuses);
    long countByBookedAtBetween(LocalDateTime startAt, LocalDateTime endAt);
    long countByStatusAndCheckedInAtBetween(BookingStatus status, LocalDateTime startAt, LocalDateTime endAt);
    List<CourseBooking> findByBookedAtAfter(LocalDateTime after);
    long countByScheduleIdAndStatus(Long scheduleId, BookingStatus status);
}
