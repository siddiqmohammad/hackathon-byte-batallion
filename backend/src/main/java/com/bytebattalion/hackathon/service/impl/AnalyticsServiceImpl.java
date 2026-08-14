package com.bytebattalion.hackathon.service.impl;

import com.bytebattalion.hackathon.entity.Team;
import com.bytebattalion.hackathon.entity.User;
import com.bytebattalion.hackathon.repository.TeamRepository;
import com.bytebattalion.hackathon.repository.UserRepository;
import com.bytebattalion.hackathon.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final UserRepository userRepository;
    private final TeamRepository teamRepository;

    @Override
    public List<Map<String, Object>> getRegistrationTrend() {
        List<User> users = userRepository.findAll();

        Map<LocalDate, Long> grouped = users.stream()
                .filter(u -> u.getCreatedAt() != null)
                .collect(Collectors.groupingBy(u -> u.getCreatedAt().toLocalDate(), Collectors.counting()));

        List<Map<String, Object>> result = new ArrayList<>();
        grouped.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    Map<String, Object> point = new LinkedHashMap<>();
                    point.put("date", entry.getKey().toString());
                    point.put("registrations", entry.getValue());
                    result.add(point);
                });
        return result;
    }

    @Override
    public List<Map<String, Object>> getTeamsByTrack() {
        List<Team> teams = teamRepository.findAll();

        Map<String, Long> grouped = teams.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getProblemStatement() != null && t.getProblemStatement().getTrack() != null
                                ? t.getProblemStatement().getTrack() : "UNASSIGNED",
                        Collectors.counting()));

        List<Map<String, Object>> result = new ArrayList<>();
        grouped.forEach((track, count) -> {
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("track", track);
            point.put("teamCount", count);
            result.add(point);
        });
        return result;
    }
}
