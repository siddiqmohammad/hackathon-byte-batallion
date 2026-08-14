package com.bytebattalion.hackathon.controller;

import com.bytebattalion.hackathon.dto.response.LeaderboardEntryResponse;
import com.bytebattalion.hackathon.service.AnalyticsService;
import com.bytebattalion.hackathon.service.LeaderboardService;
import com.bytebattalion.hackathon.util.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "Chart-friendly analytics for the organizer dashboard")
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final LeaderboardService leaderboardService;

    @GetMapping("/registrations")
    public ApiResponse<List<Map<String, Object>>> registrationTrend() {
        return ApiResponse.success("Registration trend fetched successfully", analyticsService.getRegistrationTrend());
    }

    @GetMapping("/teams-by-track")
    public ApiResponse<List<Map<String, Object>>> teamsByTrack() {
        return ApiResponse.success("Track-wise team distribution fetched successfully", analyticsService.getTeamsByTrack());
    }

    @GetMapping("/leaderboard")
    public ApiResponse<List<LeaderboardEntryResponse>> leaderboard() {
        return ApiResponse.success("Leaderboard fetched successfully", leaderboardService.getLeaderboard(null, "desc"));
    }
}
