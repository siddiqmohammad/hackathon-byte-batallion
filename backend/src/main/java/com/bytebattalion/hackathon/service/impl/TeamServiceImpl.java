package com.bytebattalion.hackathon.service.impl;

import com.bytebattalion.hackathon.dto.request.TeamCreateRequest;
import com.bytebattalion.hackathon.dto.request.TeamJoinRequest;
import com.bytebattalion.hackathon.dto.response.TeamMemberResponse;
import com.bytebattalion.hackathon.dto.response.TeamResponse;
import com.bytebattalion.hackathon.entity.ProblemStatement;
import com.bytebattalion.hackathon.entity.Team;
import com.bytebattalion.hackathon.entity.TeamMember;
import com.bytebattalion.hackathon.entity.User;
import com.bytebattalion.hackathon.enums.TeamMemberRole;
import com.bytebattalion.hackathon.exception.*;
import com.bytebattalion.hackathon.repository.ProblemStatementRepository;
import com.bytebattalion.hackathon.repository.TeamMemberRepository;
import com.bytebattalion.hackathon.repository.TeamRepository;
import com.bytebattalion.hackathon.service.TeamService;
import com.bytebattalion.hackathon.notification.NotificationService;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TeamServiceImpl implements TeamService {

    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final ProblemStatementRepository problemStatementRepository;
    private final NotificationService notificationService;

    @Value("${app.team.max-size:4}")
    private int defaultMaxSize;

    private static final String CODE_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    @Transactional
    public TeamResponse createTeam(TeamCreateRequest request, User currentUser) {
        log.info("Creating team: userId={}, teamName={}", currentUser.getId(), request.getTeamName());
        if (teamMemberRepository.existsByUser(currentUser)) {
            throw new TeamAlreadyJoinedException("You already belong to a team. Leave your current team before creating a new one.");
        }

        String teamCode = generateUniqueTeamCode();

        Team team = Team.builder()
                .teamName(request.getTeamName())
                .teamCode(teamCode)
                .teamLead(currentUser)
                .maxSize(defaultMaxSize)
                .build();

        team = teamRepository.save(team);

        TeamMember leadMember = TeamMember.builder()
                .team(team)
                .user(currentUser)
                .memberRole(TeamMemberRole.LEAD)
                .build();
        teamMemberRepository.save(leadMember);

        team.getMembers().add(leadMember);
        notificationService.create(currentUser, "Team created", "Your team '" + team.getTeamName() + "' was created successfully. Team code: " + team.getTeamCode(), "TEAM_CREATED");
        log.info("Team created: teamId={}, teamCode={}, leadId={}", team.getId(), team.getTeamCode(), currentUser.getId());
        return TeamResponse.fromWithMembers(team);
    }

    private String generateUniqueTeamCode() {
        String code;
        do {
            StringBuilder sb = new StringBuilder("TEAM-");
            for (int i = 0; i < 6; i++) {
                sb.append(CODE_CHARS.charAt(RANDOM.nextInt(CODE_CHARS.length())));
            }
            code = sb.toString();
        } while (teamRepository.existsByTeamCode(code));
        return code;
    }

    /**
     * Returns teams filtered by optional team-name search, technology and availability.
     * Technology is matched against the skills of the team's members.
     */
    @Override
    @Transactional(readOnly = true)
    public List<TeamResponse> getAllTeams(String search, String technology, boolean availableOnly) {
        List<Team> teams = (search == null || search.isBlank())
                ? teamRepository.findAll()
                : teamRepository.findByTeamNameContainingIgnoreCase(search);

        String normalizedTechnology = technology == null ? "" : technology.trim().toLowerCase();

        return teams.stream()
                .filter(team -> !availableOnly || team.getMembers().size() < team.getMaxSize())
                .filter(team -> normalizedTechnology.isBlank()
                        || team.getMembers().stream()
                                .map(TeamMember::getUser)
                                .map(User::getSkills)
                                .filter(java.util.Objects::nonNull)
                                .anyMatch(skills -> skills.toLowerCase().contains(normalizedTechnology)))
                .map(TeamResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TeamResponse getTeamById(Long teamId) {
        Team team = getTeamOrThrow(teamId);
        return TeamResponse.fromWithMembers(team);
    }

    @Override
    @Transactional
    public TeamResponse joinTeam(Long teamId, TeamJoinRequest request, User currentUser) {
        Team team = getTeamOrThrow(teamId);
        log.info("Team join attempt: teamId={}, userId={}", teamId, currentUser.getId());

        if (request != null && request.getTeamCode() != null && !request.getTeamCode().isBlank()
                && !team.getTeamCode().equalsIgnoreCase(request.getTeamCode())) {
            throw new BadRequestException("Team code does not match the selected team");
        }

        if (teamMemberRepository.existsByUser(currentUser)) {
            throw new TeamAlreadyJoinedException("You already belong to a team. A participant cannot join multiple teams.");
        }

        long currentSize = teamMemberRepository.countByTeam(team);
        if (currentSize >= team.getMaxSize()) {
            throw new BadRequestException("Team has reached its maximum size of " + team.getMaxSize());
        }

        TeamMember member = TeamMember.builder()
                .team(team)
                .user(currentUser)
                .memberRole(TeamMemberRole.MEMBER)
                .build();
        teamMemberRepository.save(member);
        team.getMembers().add(member);
        notificationService.create(team.getTeamLead(), "New team member joined", currentUser.getName() + " joined your team '" + team.getTeamName() + "'.", "TEAM_MEMBER_JOINED");
        notificationService.create(currentUser, "Team joined", "You joined team '" + team.getTeamName() + "'.", "TEAM_JOINED");
        log.info("Team member joined: teamId={}, userId={}, currentSize={}/{}", teamId, currentUser.getId(), currentSize + 1, team.getMaxSize());

        return TeamResponse.fromWithMembers(team);
    }

    @Override
    @Transactional
    public void leaveTeam(Long teamId, User currentUser) {
        Team team = getTeamOrThrow(teamId);

        TeamMember membership = teamMemberRepository.findByUser(currentUser)
                .orElseThrow(() -> new BadRequestException("You are not a member of any team"));

        if (!membership.getTeam().getId().equals(teamId)) {
            throw new ForbiddenException("You are not a member of this team");
        }

        if (membership.getMemberRole() == TeamMemberRole.LEAD) {
            throw new BadRequestException("Team lead cannot leave the team. Transfer leadership or disband the team via admin.");
        }

        teamMemberRepository.delete(membership);
        notificationService.create(team.getTeamLead(), "Team member left", currentUser.getName() + " left your team '" + team.getTeamName() + "'.", "TEAM_MEMBER_LEFT");
        log.info("Team member left: teamId={}, userId={}", teamId, currentUser.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeamMemberResponse> getTeamMembers(Long teamId) {
        Team team = getTeamOrThrow(teamId);
        return teamMemberRepository.findByTeam(team).stream()
                .map(TeamMemberResponse::from)
                .toList();
    }

    @Override
    @Transactional
    public TeamResponse selectProblemStatement(Long teamId, Long problemId, User currentUser) {
        Team team = getTeamOrThrow(teamId);

        if (!team.getTeamLead().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("Only the team lead can select a problem statement");
        }

        if (team.getProblemStatement() != null) {
            throw new BadRequestException("Team already has a problem statement selected. A team can select only one problem statement.");
        }

        ProblemStatement problem = problemStatementRepository.findById(problemId)
                .orElseThrow(() -> new ResourceNotFoundException("Problem statement not found with id: " + problemId));

        if (!Boolean.TRUE.equals(problem.getActive())) {
            throw new BadRequestException("Selected problem statement is not active");
        }

        team.setProblemStatement(problem);
        team = teamRepository.save(team);
        notificationService.create(currentUser, "Problem statement selected", "Problem statement " + problemId + " was selected for team '" + team.getTeamName() + "'.", "PROBLEM_SELECTED");
        log.info("Problem statement selected: teamId={}, problemId={}, userId={}", teamId, problemId, currentUser.getId());

        return TeamResponse.fromWithMembers(team);
    }

    private Team getTeamOrThrow(Long teamId) {
        return teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found with id: " + teamId));
    }
}
