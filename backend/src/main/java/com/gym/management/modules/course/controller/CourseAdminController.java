package com.gym.management.modules.course.controller;

import com.gym.management.common.api.ApiResponse;
import com.gym.management.modules.course.dto.CourseResponse;
import com.gym.management.modules.course.dto.CreateCourseRequest;
import com.gym.management.modules.course.dto.CreateScheduleRequest;
import com.gym.management.modules.course.dto.ScheduleResponse;
import com.gym.management.modules.course.dto.PublishCourseRequest;
import com.gym.management.modules.course.dto.PublishedCourseResponse;
import com.gym.management.modules.course.service.CourseAdminService;
import com.gym.management.modules.course.service.CoursePublishingService;
import com.gym.management.modules.course.service.CourseScheduleService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/courses")
public class CourseAdminController {

    private final CourseAdminService courseService;
    private final CourseScheduleService scheduleService;
    private final CoursePublishingService publishingService;

    public CourseAdminController(CourseAdminService courseService, CourseScheduleService scheduleService,
                                 CoursePublishingService publishingService) {
        this.courseService = courseService;
        this.scheduleService = scheduleService;
        this.publishingService = publishingService;
    }

    @PostMapping
    public ApiResponse<CourseResponse> create(@Valid @RequestBody CreateCourseRequest request) {
        return ApiResponse.success("课程创建成功", courseService.create(request));
    }

    @GetMapping
    public ApiResponse<List<CourseResponse>> list() {
        return ApiResponse.success(courseService.list());
    }

    @PostMapping("/schedules")
    public ApiResponse<ScheduleResponse> createSchedule(@Valid @RequestBody CreateScheduleRequest request) {
        return ApiResponse.success("排课成功", scheduleService.create(request));
    }

    @PostMapping("/publish")
    public ApiResponse<PublishedCourseResponse> publish(@Valid @RequestBody PublishCourseRequest request) {
        return ApiResponse.success("课程创建并发布成功", publishingService.publish(request));
    }
}
