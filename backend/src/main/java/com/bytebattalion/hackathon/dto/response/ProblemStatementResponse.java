package com.bytebattalion.hackathon.dto.response;

import com.bytebattalion.hackathon.entity.ProblemStatement;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProblemStatementResponse {
    private Long id;
    private String title;
    private String description;
    private String track;
    private String difficulty;
    private Boolean active;
    private LocalDateTime createdAt;

    public static ProblemStatementResponse from(ProblemStatement ps) {
        return ProblemStatementResponse.builder()
                .id(ps.getId())
                .title(ps.getTitle())
                .description(ps.getDescription())
                .track(ps.getTrack())
                .difficulty(ps.getDifficulty())
                .active(ps.getActive())
                .createdAt(ps.getCreatedAt())
                .build();
    }
}
