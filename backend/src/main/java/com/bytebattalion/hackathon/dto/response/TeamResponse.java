package com.bytebattalion.hackathon.dto.response;

import com.bytebattalion.hackathon.entity.Team;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeamResponse {
    private Long id;
    private String teamName;
    private String teamCode;
    private Long teamLeadId;
    private String teamLeadName;
    private ProblemStatementResponse problemStatement;
    private Integer maxSize;
    private int currentSize;
    private int availableSlots;
    private boolean available;
    private LocalDateTime createdAt;
    private List<TeamMemberResponse> members;

    public static TeamResponse from(Team team) {
        return TeamResponse.builder()
                .id(team.getId())
                .teamName(team.getTeamName())
                .teamCode(team.getTeamCode())
                .teamLeadId(team.getTeamLead().getId())
                .teamLeadName(team.getTeamLead().getName())
                .problemStatement(team.getProblemStatement() != null
                        ? ProblemStatementResponse.from(team.getProblemStatement()) : null)
                .maxSize(team.getMaxSize())
                .currentSize(team.getMembers() != null ? team.getMembers().size() : 0)
                .availableSlots(Math.max(0, team.getMaxSize() - (team.getMembers() != null ? team.getMembers().size() : 0)))
                .available(team.getMembers() != null && team.getMembers().size() < team.getMaxSize())
                .createdAt(team.getCreatedAt())
                .build();
    }

    public static TeamResponse fromWithMembers(Team team) {
        TeamResponse response = from(team);
        response.setMembers(team.getMembers().stream()
                .map(TeamMemberResponse::from)
                .toList());
        return response;
    }
}
