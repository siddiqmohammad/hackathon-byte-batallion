package com.bytebattalion.hackathon.service;

import com.bytebattalion.hackathon.dto.request.TeamCreateRequest;
import com.bytebattalion.hackathon.dto.request.TeamJoinRequest;
import com.bytebattalion.hackathon.dto.response.TeamMemberResponse;
import com.bytebattalion.hackathon.dto.response.TeamResponse;
import com.bytebattalion.hackathon.entity.User;

import java.util.List;

public interface TeamService {
    TeamResponse createTeam(TeamCreateRequest request, User currentUser);
    List<TeamResponse> getAllTeams(String search, String technology, boolean availableOnly);
    TeamResponse getTeamById(Long teamId);
    TeamResponse joinTeam(Long teamId, TeamJoinRequest request, User currentUser);
    void leaveTeam(Long teamId, User currentUser);
    List<TeamMemberResponse> getTeamMembers(Long teamId);
    TeamResponse selectProblemStatement(Long teamId, Long problemId, User currentUser);
}
