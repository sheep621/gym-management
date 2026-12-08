package com.gym.management.modules.course.service;

import com.gym.management.common.exception.BusinessException;
import com.gym.management.modules.coach.domain.CoachProfile;
import com.gym.management.modules.coach.repository.CoachProfileRepository;
import com.gym.management.modules.course.domain.Course;
import com.gym.management.modules.course.domain.CourseSchedule;
import com.gym.management.modules.course.domain.ScheduleStatus;
import com.gym.management.modules.course.dto.CreateScheduleRequest;
import com.gym.management.modules.course.dto.ScheduleResponse;
import com.gym.management.modules.course.repository.CourseRepository;
import com.gym.management.modules.course.repository.CourseScheduleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CourseScheduleService {

    private final CourseRepository courseRepository;
    private final CoachProfileRepository coachRepository;
    private final CourseScheduleRepository scheduleRepository;

    public CourseScheduleService(CourseRepository courseRepository, CoachProfileRepository coachRepository,
                                 CourseScheduleRepository scheduleRepository) {
        this.courseRepository = courseRepository;
        this.coachRepository = coachRepository;
        this.scheduleRepository = scheduleRepository;
    }

    @Transactional
    public ScheduleResponse create(CreateScheduleRequest request) {
        if (!request.endAt().isAfter(request.startAt())) {
            throw new BusinessException("结束时间必须晚于开始时间");
        }
        Course course = courseRepository.findById(request.courseId())
                .filter(Course::isActive)
                .orElseThrow(() -> new BusinessException("课程不存在或已停用"));
        CoachProfile coach = coachRepository.findByUserUsername(request.coachUsername())
                .orElseThrow(() -> new BusinessException("教练不存在"));
        if (scheduleRepository.countByCoachIdAndStatusAndStartAtLessThanAndEndAtGreaterThan(coach.getId(),
                ScheduleStatus.PUBLISHED, request.endAt(), request.startAt()) > 0) {
            throw new BusinessException("教练在该时间段已有其他课程");
        }
        if (scheduleRepository.countByLocationAndStatusAndStartAtLessThanAndEndAtGreaterThan(request.location(),
                ScheduleStatus.PUBLISHED, request.endAt(), request.startAt()) > 0) {
            throw new BusinessException("上课地点在该时间段已被占用");
        }
        Integer capacity = request.capacity() == null ? course.getCapacity() : request.capacity();
        return toResponse(scheduleRepository.save(new CourseSchedule(course, coach, request.startAt(), request.endAt(),
                request.location(), capacity)));
    }

    @Transactional(readOnly = true)
    public List<ScheduleResponse> listUpcoming() {
        return scheduleRepository.findByStatusAndStartAtAfterOrderByStartAtAsc(ScheduleStatus.PUBLISHED,
                LocalDateTime.now()).stream().map(this::toResponse).toList();
    }

    private ScheduleResponse toResponse(CourseSchedule schedule) {
        return new ScheduleResponse(schedule.getId(), schedule.getCourse().getId(), schedule.getCourse().getName(),
                schedule.getCoach().getUser().getUsername(), schedule.getCoach().getRealName(), schedule.getStartAt(),
                schedule.getEndAt(), schedule.getLocation(), schedule.getCapacity(), schedule.getStatus());
    }
}

