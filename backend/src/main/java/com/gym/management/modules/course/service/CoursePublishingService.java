package com.gym.management.modules.course.service;

import com.gym.management.modules.course.dto.CourseResponse;
import com.gym.management.modules.course.dto.CreateCourseRequest;
import com.gym.management.modules.course.dto.CreateScheduleRequest;
import com.gym.management.modules.course.dto.PublishCourseRequest;
import com.gym.management.modules.course.dto.PublishedCourseResponse;
import com.gym.management.modules.course.dto.ScheduleResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CoursePublishingService {

    private final CourseAdminService courseService;
    private final CourseScheduleService scheduleService;

    public CoursePublishingService(CourseAdminService courseService, CourseScheduleService scheduleService) {
        this.courseService = courseService;
        this.scheduleService = scheduleService;
    }

    @Transactional
    public PublishedCourseResponse publish(PublishCourseRequest request) {
        CourseResponse course = courseService.create(new CreateCourseRequest(request.name(), request.category(),
                request.description(), request.durationMinutes(), request.capacity()));
        ScheduleResponse schedule = scheduleService.create(new CreateScheduleRequest(course.id(),
                request.coachUsername(), request.startAt(), request.endAt(), request.location(), request.capacity()));
        return new PublishedCourseResponse(course, schedule);
    }
}
