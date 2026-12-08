package com.gym.management.modules.coach.controller;

import com.gym.management.common.api.ApiResponse;
import com.gym.management.modules.coach.dto.CoachResponse;
import com.gym.management.modules.coach.dto.CreateCoachRequest;
import com.gym.management.modules.coach.service.CoachAdminService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/coaches")
public class CoachAdminController {

    private final CoachAdminService coachAdminService;

    public CoachAdminController(CoachAdminService coachAdminService) {
        this.coachAdminService = coachAdminService;
    }

    @PostMapping
    public ApiResponse<CoachResponse> create(@Valid @RequestBody CreateCoachRequest request) {
        return ApiResponse.success("教练创建成功", coachAdminService.create(request));
    }

    @GetMapping
    public ApiResponse<List<CoachResponse>> list() {
        return ApiResponse.success(coachAdminService.list());
    }
}
