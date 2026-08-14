package com.bytebattalion.hackathon.controller;

import com.bytebattalion.hackathon.dto.response.LeaderboardEntryResponse;
import com.bytebattalion.hackathon.service.LeaderboardService;
import com.bytebattalion.hackathon.util.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaderboard")
@RequiredArgsConstructor
@Tag(name = "Leaderboard", description = "Dynamically calculated leaderboard ranking")
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    @GetMapping
    public ApiResponse<List<LeaderboardEntryResponse>> getLeaderboard(@RequestParam(required = false) String track,
                                                                        @RequestParam(required = false) String sort) {
        return ApiResponse.success("Leaderboard fetched successfully", leaderboardService.getLeaderboard(track, sort));
    }
}
