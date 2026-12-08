package com.gym.management.modules.course.repository;

import com.gym.management.modules.course.domain.CourseSchedule;
import com.gym.management.modules.course.domain.ScheduleStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface CourseScheduleRepository extends JpaRepository<CourseSchedule, Long> {
    long countByCoachIdAndStatusAndStartAtLessThanAndEndAtGreaterThan(Long coachId, ScheduleStatus status,
                                                                        LocalDateTime endAt, LocalDateTime startAt);
    long countByLocationAndStatusAndStartAtLessThanAndEndAtGreaterThan(String location, ScheduleStatus status,
                                                                         LocalDateTime endAt, LocalDateTime startAt);
    List<CourseSchedule> findByStatusAndStartAtAfterOrderByStartAtAsc(ScheduleStatus status, LocalDateTime startAt);
    long countByStatusAndStartAtAfter(ScheduleStatus status, LocalDateTime startAt);
    long countByStatusAndStartAtBetween(ScheduleStatus status, LocalDateTime startAt, LocalDateTime endAt);
    List<CourseSchedule> findByCoachIdAndStartAtAfterOrderByStartAtAsc(Long coachId, LocalDateTime startAt);
    List<CourseSchedule> findByCoachIdAndEndAtBeforeOrderByStartAtDesc(Long coachId, LocalDateTime endAt);
}
