package com.sistek.sos.analysis_dashboard.controllers.api;

import com.sistek.sos.analysis_dashboard.dto.ApiResponse;
import com.sistek.sos.analysis_dashboard.dto.DashboardStatsDto;
import com.sistek.sos.analysis_dashboard.services.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardApiController {

    private final DashboardService dashboardService;

    public DashboardApiController(
            DashboardService dashboardService
    ) {
        this.dashboardService = dashboardService;
    }

    // Dashboard ozetlerini standart ApiResponse zarfi icinde HTTP 200 ile dondurur.
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<DashboardStatsDto>>
    getDashboardStats() {

        DashboardStatsDto stats =
                dashboardService.getDashboardStats();

        return ResponseEntity.ok(
                ApiResponse.success(stats)
        );
    }
}
