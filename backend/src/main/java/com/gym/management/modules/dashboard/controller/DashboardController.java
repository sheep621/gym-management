package com.gym.management.modules.dashboard.controller;

import com.gym.management.common.api.ApiResponse;
import com.gym.management.modules.dashboard.dto.DashboardResponse;
import com.gym.management.modules.dashboard.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/overview")
    public ApiResponse<DashboardResponse> overview() {
        return ApiResponse.success(dashboardService.overview());
    }
}

