package com.bytebattalion.hackathon.service;

import com.bytebattalion.hackathon.dto.response.LeaderboardEntryResponse;

import java.util.List;

public interface LeaderboardService {
    List<LeaderboardEntryResponse> getLeaderboard(String track, String sort);
}
