package com.bytebattalion.hackathon.service;

import java.util.List;
import java.util.Map;

public interface AnalyticsService {
    List<Map<String, Object>> getRegistrationTrend();
    List<Map<String, Object>> getTeamsByTrack();
}
