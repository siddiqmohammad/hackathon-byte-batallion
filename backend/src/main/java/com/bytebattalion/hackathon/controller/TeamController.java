package com.bytebattalion.hackathon.controller;

import com.bytebattalion.hackathon.dto.request.TeamCreateRequest;
import com.bytebattalion.hackathon.dto.request.TeamJoinRequest;
import com.bytebattalion.hackathon.dto.response.TeamMemberResponse;
import com.bytebattalion.hackathon.dto.response.TeamResponse;
import com.bytebattalion.hackathon.security.SecurityUser;
import com.bytebattalion.hackathon.service.TeamService;
import com.bytebattalion.hackathon.util.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
@RequiredArgsConstructor
@Tag(name = "Teams", description = "Team creation, joining, leaving, availability and problem selection")
public class TeamController {

    private final TeamService teamService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<TeamResponse> createTeam(@Valid @RequestBody TeamCreateRequest request,
                                                 @AuthenticationPrincipal SecurityUser currentUser) {
        return ApiResponse.success("Team created successfully", teamService.createTeam(request, currentUser.getUser()));
    }

    @GetMapping
    public ApiResponse<List<TeamResponse>> getAllTeams(@RequestParam(required = false) String search,
                                                         @RequestParam(required = false) String technology,
                                                         @RequestParam(defaultValue = "false") boolean availableOnly) {
        return ApiResponse.success("Teams fetched successfully",
                teamService.getAllTeams(search, technology, availableOnly));
    }

    @GetMapping("/available")
    public ApiResponse<List<TeamResponse>> getAvailableTeams() {
        return ApiResponse.success("Available teams fetched successfully", teamService.getAllTeams(null, null, true));
    }

    @GetMapping("/{id}")
    public ApiResponse<TeamResponse> getTeamById(@PathVariable Long id) {
        return ApiResponse.success("Team fetched successfully", teamService.getTeamById(id));
    }

    @PostMapping("/{teamId}/join")
    public ApiResponse<TeamResponse> joinTeam(@PathVariable Long teamId,
                                               @RequestBody(required = false) TeamJoinRequest request,
                                               @AuthenticationPrincipal SecurityUser currentUser) {
        return ApiResponse.success("Joined team successfully", teamService.joinTeam(teamId, request, currentUser.getUser()));
    }

    @DeleteMapping("/{teamId}/leave")
    public ApiResponse<Void> leaveTeam(@PathVariable Long teamId, @AuthenticationPrincipal SecurityUser currentUser) {
        teamService.leaveTeam(teamId, currentUser.getUser());
        return ApiResponse.success("Left team successfully");
    }

    @GetMapping("/{teamId}/members")
    public ApiResponse<List<TeamMemberResponse>> getTeamMembers(@PathVariable Long teamId) {
        return ApiResponse.success("Team members fetched successfully", teamService.getTeamMembers(teamId));
    }

    @PutMapping("/{teamId}/problem/{problemId}")
    public ApiResponse<TeamResponse> selectProblemStatement(@PathVariable Long teamId,
                                                              @PathVariable Long problemId,
                                                              @AuthenticationPrincipal SecurityUser currentUser) {
        return ApiResponse.success("Problem statement selected successfully",
                teamService.selectProblemStatement(teamId, problemId, currentUser.getUser()));
    }
}
