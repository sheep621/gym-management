package com.gym.management.modules.dashboard.service;

import com.gym.management.modules.booking.domain.BookingStatus;
import com.gym.management.modules.booking.repository.CourseBookingRepository;
import com.gym.management.modules.course.domain.ScheduleStatus;
import com.gym.management.modules.course.repository.CourseRepository;
import com.gym.management.modules.course.repository.CourseScheduleRepository;
import com.gym.management.modules.dashboard.dto.DashboardResponse;
import com.gym.management.modules.member.domain.CardStatus;
import com.gym.management.modules.member.repository.MemberCardRepository;
import com.gym.management.modules.user.domain.SystemUser;
import com.gym.management.modules.user.domain.UserRole;
import com.gym.management.modules.user.repository.SystemUserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final SystemUserRepository userRepository;
    private final MemberCardRepository cardRepository;
    private final CourseRepository courseRepository;
    private final CourseScheduleRepository scheduleRepository;
    private final CourseBookingRepository bookingRepository;

    public DashboardService(SystemUserRepository userRepository, MemberCardRepository cardRepository,
                            CourseRepository courseRepository, CourseScheduleRepository scheduleRepository,
                            CourseBookingRepository bookingRepository) {
        this.userRepository = userRepository;
        this.cardRepository = cardRepository;
        this.courseRepository = courseRepository;
        this.scheduleRepository = scheduleRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResponse overview() {
        LocalDate today = LocalDate.now();
        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime tomorrow = today.plusDays(1).atStartOfDay();
        LocalDateTime sevenDaysAgo = today.minusDays(6).atStartOfDay();

        return new DashboardResponse(
                userRepository.countByRole(UserRole.MEMBER),
                userRepository.countByRole(UserRole.COACH),
                cardRepository.countByStatus(CardStatus.ACTIVE),
                courseRepository.countByActiveTrue(),
                scheduleRepository.countByStatusAndStartAtAfter(ScheduleStatus.PUBLISHED, LocalDateTime.now()),
                bookingRepository.countByBookedAtBetween(todayStart, tomorrow),
                bookingRepository.countByStatusAndCheckedInAtBetween(BookingStatus.ATTENDED, todayStart, tomorrow),
                buildMemberTrend(sevenDaysAgo),
                buildBookingTrend(sevenDaysAgo)
        );
    }

    private List<DashboardResponse.TrendPoint> buildMemberTrend(LocalDateTime after) {
        Map<LocalDate, Long> values = userRepository.findByRoleAndCreatedAtAfter(UserRole.MEMBER, after).stream()
                .collect(Collectors.groupingBy(user -> user.getCreatedAt().toLocalDate(), Collectors.counting()));
        return buildSevenDayPoints(values::get);
    }

    private List<DashboardResponse.TrendPoint> buildBookingTrend(LocalDateTime after) {
        Map<LocalDate, Long> values = bookingRepository.findByBookedAtAfter(after).stream()
                .collect(Collectors.groupingBy(booking -> booking.getBookedAt().toLocalDate(), Collectors.counting()));
        return buildSevenDayPoints(values::get);
    }

    private List<DashboardResponse.TrendPoint> buildSevenDayPoints(Function<LocalDate, Long> values) {
        List<DashboardResponse.TrendPoint> points = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            points.add(new DashboardResponse.TrendPoint(date.toString(), values.apply(date) == null ? 0 : values.apply(date)));
        }
        return points;
    }
}

