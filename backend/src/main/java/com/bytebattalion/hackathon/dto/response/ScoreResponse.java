package com.bytebattalion.hackathon.dto.response;

import com.bytebattalion.hackathon.entity.Score;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScoreResponse {
    private Long id;
    private Long submissionId;
    private Long judgeId;
    private String judgeName;
    private Integer innovationScore;
    private Integer technicalScore;
    private Integer uiuxScore;
    private Integer problemSolvingScore;
    private Integer presentationScore;
    private Integer totalScore;
    private Double averageScore;
    private String comments;
    private LocalDateTime evaluatedAt;

    public static ScoreResponse from(Score s) {
        return ScoreResponse.builder()
                .id(s.getId())
                .submissionId(s.getSubmission().getId())
                .judgeId(s.getJudge().getId())
                .judgeName(s.getJudge().getName())
                .innovationScore(s.getInnovationScore())
                .technicalScore(s.getTechnicalScore())
                .uiuxScore(s.getUiuxScore())
                .problemSolvingScore(s.getProblemSolvingScore())
                .presentationScore(s.getPresentationScore())
                .totalScore(s.getTotalScore())
                .averageScore(s.getAverageScore())
                .comments(s.getComments())
                .evaluatedAt(s.getEvaluatedAt())
                .build();
    }
}
