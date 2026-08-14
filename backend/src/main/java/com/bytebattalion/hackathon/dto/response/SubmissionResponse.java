package com.bytebattalion.hackathon.dto.response;

import com.bytebattalion.hackathon.entity.Submission;
import com.bytebattalion.hackathon.enums.SubmissionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubmissionResponse {
    private Long id;
    private Long teamId;
    private String teamName;
    private String repositoryUrl;
    private String description;
    private String demoUrl;
    private LocalDateTime submittedAt;
    private SubmissionStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static SubmissionResponse from(Submission s) {
        return SubmissionResponse.builder()
                .id(s.getId())
                .teamId(s.getTeam().getId())
                .teamName(s.getTeam().getTeamName())
                .repositoryUrl(s.getRepositoryUrl())
                .description(s.getDescription())
                .demoUrl(s.getDemoUrl())
                .submittedAt(s.getSubmittedAt())
                .status(s.getStatus())
                .createdAt(s.getCreatedAt())
                .updatedAt(s.getUpdatedAt())
                .build();
    }
}
