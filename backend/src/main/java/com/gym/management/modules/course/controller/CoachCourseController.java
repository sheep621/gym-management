package com.gym.management.modules.course.controller;

import com.gym.management.common.api.ApiResponse;
import com.gym.management.modules.booking.dto.BookingResponse;
import com.gym.management.modules.course.dto.CoachCourseResponse;
import com.gym.management.modules.course.service.CoachCourseService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/coach/courses")
public class CoachCourseController {

    private final CoachCourseService courseService;

    public CoachCourseController(CoachCourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public ApiResponse<List<CoachCourseResponse>> list(Authentication authentication,
                                                      @RequestParam(defaultValue = "upcoming") String phase) {
        return ApiResponse.success(courseService.list(authentication.getName(), phase, isAdmin(authentication)));
    }

    @GetMapping("/{scheduleId}/students")
    public ApiResponse<List<BookingResponse>> students(Authentication authentication,
                                                       @PathVariable Long scheduleId) {
        return ApiResponse.success(courseService.students(authentication.getName(), scheduleId,
                isAdmin(authentication)));
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);
    }
}
