package com.bytebattalion.hackathon.controller;

import com.bytebattalion.hackathon.dto.response.DashboardResponse;
import com.bytebattalion.hackathon.service.DashboardService;
import com.bytebattalion.hackathon.util.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Admin Dashboard", description = "Organizer/Admin dashboard statistics")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/dashboard")
    public ApiResponse<DashboardResponse> getDashboard() {
        return ApiResponse.success("Dashboard stats fetched successfully", dashboardService.getDashboardStats());
    }
}
