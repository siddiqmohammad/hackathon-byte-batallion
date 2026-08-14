package com.bytebattalion.hackathon.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeaderboardEntryResponse {
    private int rank;
    private Long teamId;
    private String teamName;
    private String problemStatementTitle;
    private String track;
    private Double averageScore;
    private int numberOfJudges;
    private String submissionStatus;
}
