package com.bytebattalion.hackathon.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {
    private long totalParticipants;
    private long totalTeams;
    private long totalSubmissions;
    private long totalJudges;
    private long submittedProjects;
    private long pendingSubmissions;
    private long evaluatedSubmissions;
}
