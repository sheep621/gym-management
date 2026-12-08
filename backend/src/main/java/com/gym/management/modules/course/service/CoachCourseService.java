package com.gym.management.modules.course.service;

import com.gym.management.common.exception.BusinessException;
import com.gym.management.modules.booking.domain.BookingStatus;
import com.gym.management.modules.booking.dto.BookingResponse;
import com.gym.management.modules.booking.service.BookingService;
import com.gym.management.modules.booking.repository.CourseBookingRepository;
import com.gym.management.modules.coach.domain.CoachProfile;
import com.gym.management.modules.coach.repository.CoachProfileRepository;
import com.gym.management.modules.course.domain.CourseSchedule;
import com.gym.management.modules.course.dto.CoachCourseResponse;
import com.gym.management.modules.course.repository.CourseScheduleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CoachCourseService {

    private final CoachProfileRepository coachRepository;
    private final CourseScheduleRepository scheduleRepository;
    private final CourseBookingRepository bookingRepository;
    private final BookingService bookingService;

    public CoachCourseService(CoachProfileRepository coachRepository,
                              CourseScheduleRepository scheduleRepository,
                              CourseBookingRepository bookingRepository,
                              BookingService bookingService) {
        this.coachRepository = coachRepository;
        this.scheduleRepository = scheduleRepository;
        this.bookingRepository = bookingRepository;
        this.bookingService = bookingService;
    }

    @Transactional(readOnly = true)
    public List<CoachCourseResponse> list(String username, String phase, boolean admin) {
        if (admin) {
            throw new BusinessException("管理员请通过后台排课模块查看全部课程");
        }
        CoachProfile coach = coachRepository.findByUserUsername(username)
                .orElseThrow(() -> new BusinessException("教练档案不存在"));
        LocalDateTime now = LocalDateTime.now();
        if ("completed".equalsIgnoreCase(phase)) {
            return scheduleRepository.findByCoachIdAndEndAtBeforeOrderByStartAtDesc(coach.getId(), now).stream()
                    .map(schedule -> toResponse(schedule, "COMPLETED")).toList();
        }
        return scheduleRepository.findByCoachIdAndStartAtAfterOrderByStartAtAsc(coach.getId(), now).stream()
                .map(schedule -> toResponse(schedule, "UPCOMING")).toList();
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> students(String username, Long scheduleId, boolean admin) {
        return bookingService.scheduleBookings(username, scheduleId, admin);
    }

    private CoachCourseResponse toResponse(CourseSchedule schedule, String phase) {
        long booked = bookingRepository.countByScheduleIdAndStatusIn(schedule.getId(),
                List.of(BookingStatus.BOOKED, BookingStatus.ATTENDED, BookingStatus.ABSENT));
        long attended = bookingRepository.countByScheduleIdAndStatus(schedule.getId(), BookingStatus.ATTENDED);
        return new CoachCourseResponse(schedule.getId(), schedule.getCourse().getId(),
                schedule.getCourse().getName(), schedule.getCourse().getCategory(), schedule.getStartAt(),
                schedule.getEndAt(), schedule.getLocation(), schedule.getCapacity(), schedule.getStatus(),
                phase, booked, attended);
    }
}
