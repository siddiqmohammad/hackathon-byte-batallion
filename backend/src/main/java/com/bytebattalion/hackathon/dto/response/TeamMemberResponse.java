package com.bytebattalion.hackathon.dto.response;

import com.bytebattalion.hackathon.entity.TeamMember;
import com.bytebattalion.hackathon.enums.TeamMemberRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeamMemberResponse {
    private Long userId;
    private String name;
    private String email;
    private TeamMemberRole memberRole;

    public static TeamMemberResponse from(TeamMember tm) {
        return TeamMemberResponse.builder()
                .userId(tm.getUser().getId())
                .name(tm.getUser().getName())
                .email(tm.getUser().getEmail())
                .memberRole(tm.getMemberRole())
                .build();
    }
}
