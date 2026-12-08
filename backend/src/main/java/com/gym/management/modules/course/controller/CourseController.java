package com.gym.management.modules.course.controller;

import com.gym.management.common.api.ApiResponse;
import com.gym.management.modules.course.dto.ScheduleResponse;
import com.gym.management.modules.course.service.CourseScheduleService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseScheduleService scheduleService;

    public CourseController(CourseScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @GetMapping("/schedules")
    public ApiResponse<List<ScheduleResponse>> listUpcomingSchedules() {
        return ApiResponse.success(scheduleService.listUpcoming());
    }
}

