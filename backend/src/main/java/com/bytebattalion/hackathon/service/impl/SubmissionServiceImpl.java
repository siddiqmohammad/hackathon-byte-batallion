package com.bytebattalion.hackathon.service.impl;

import com.bytebattalion.hackathon.dto.request.SubmissionRequest;
import com.bytebattalion.hackathon.dto.response.SubmissionResponse;
import com.bytebattalion.hackathon.entity.Event;
import com.bytebattalion.hackathon.entity.Submission;
import com.bytebattalion.hackathon.entity.Team;
import com.bytebattalion.hackathon.entity.TeamMember;
import com.bytebattalion.hackathon.entity.User;
import com.bytebattalion.hackathon.enums.SubmissionStatus;
import com.bytebattalion.hackathon.exception.*;
import com.bytebattalion.hackathon.repository.EventRepository;
import com.bytebattalion.hackathon.repository.SubmissionRepository;
import com.bytebattalion.hackathon.repository.TeamMemberRepository;
import com.bytebattalion.hackathon.service.SubmissionService;
import com.bytebattalion.hackathon.notification.NotificationService;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubmissionServiceImpl implements SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final EventRepository eventRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public SubmissionResponse createOrUpdateDraft(SubmissionRequest request, User currentUser) {
        Team team = getTeamLedBy(currentUser);
        log.info("Creating/updating draft: teamId={}, userId={}", team.getId(), currentUser.getId());
        ensureTeamHasProblem(team);
        ensureDeadlineNotPassed();

        Optional<Submission> existing = submissionRepository.findByTeam(team);
        Submission submission;
        if (existing.isPresent()) {
            submission = existing.get();
            if (submission.getStatus() == SubmissionStatus.LOCKED || submission.getStatus() == SubmissionStatus.SUBMITTED
                    || submission.getStatus() == SubmissionStatus.EVALUATED || submission.getStatus() == SubmissionStatus.UNDER_REVIEW) {
                throw new InvalidSubmissionException("Submission has already been finalized and cannot be edited as a draft");
            }
            submission.setRepositoryUrl(request.getRepositoryUrl());
            submission.setDescription(request.getDescription());
            submission.setDemoUrl(request.getDemoUrl());
        } else {
            submission = Submission.builder()
                    .team(team)
                    .repositoryUrl(request.getRepositoryUrl())
                    .description(request.getDescription())
                    .demoUrl(request.getDemoUrl())
                    .status(SubmissionStatus.DRAFT)
                    .build();
        }

        return SubmissionResponse.from(submissionRepository.save(submission));
    }

    @Override
    @Transactional(readOnly = true)
    public SubmissionResponse getById(Long id) {
        return SubmissionResponse.from(getOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public SubmissionResponse getByTeam(Long teamId) {
        Submission submission = submissionRepository.findAll().stream()
                .filter(s -> s.getTeam().getId().equals(teamId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("No submission found for team id: " + teamId));
        return SubmissionResponse.from(submission);
    }

    @Override
    @Transactional
    public SubmissionResponse update(Long id, SubmissionRequest request, User currentUser) {
        Submission submission = getOrThrow(id);
        validateOwnership(submission, currentUser);

        if (isDeadlinePassed() || submission.getStatus() == SubmissionStatus.LOCKED) {
            submission.setStatus(SubmissionStatus.LOCKED);
            submissionRepository.save(submission);
            throw new DeadlinePassedException("Submission deadline has passed. Submission is locked and cannot be edited.");
        }

        if (submission.getStatus() == SubmissionStatus.SUBMITTED || submission.getStatus() == SubmissionStatus.EVALUATED
                || submission.getStatus() == SubmissionStatus.UNDER_REVIEW) {
            throw new InvalidSubmissionException("Final submission cannot be edited once submitted");
        }

        submission.setRepositoryUrl(request.getRepositoryUrl());
        submission.setDescription(request.getDescription());
        submission.setDemoUrl(request.getDemoUrl());

        return SubmissionResponse.from(submissionRepository.save(submission));
    }

    @Override
    @Transactional
    public SubmissionResponse finalSubmit(Long id, User currentUser) {
        Submission submission = getOrThrow(id);
        validateOwnership(submission, currentUser);

        Team team = submission.getTeam();
        if (!team.getTeamLead().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("Only the team lead can perform the final submission");
        }

        if (team.getProblemStatement() == null) {
            throw new InvalidSubmissionException("Team must select a problem statement before submitting");
        }

        if (isDeadlinePassed()) {
            submission.setStatus(SubmissionStatus.LOCKED);
            submissionRepository.save(submission);
            throw new DeadlinePassedException("Submission deadline has passed. Final submission is not allowed.");
        }

        if (submission.getStatus() == SubmissionStatus.SUBMITTED || submission.getStatus() == SubmissionStatus.EVALUATED
                || submission.getStatus() == SubmissionStatus.UNDER_REVIEW) {
            throw new InvalidSubmissionException("Only one final submission is allowed per team");
        }

        submission.setStatus(SubmissionStatus.SUBMITTED);
        submission.setSubmittedAt(LocalDateTime.now());
        Submission saved = submissionRepository.save(submission);
        notificationService.create(currentUser, "Submission submitted", "Your team '" + team.getTeamName() + "' final submission was recorded successfully.", "SUBMISSION_SUBMITTED");
        team.getMembers().stream()
                .map(TeamMember::getUser)
                .filter(member -> !member.getId().equals(currentUser.getId()))
                .forEach(member -> notificationService.create(member, "Team submission completed", "Team '" + team.getTeamName() + "' has submitted the project.", "SUBMISSION_SUBMITTED"));
        log.info("Final submission completed: submissionId={}, teamId={}, userId={}", saved.getId(), team.getId(), currentUser.getId());

        return SubmissionResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubmissionResponse> getAll(String status) {
        List<Submission> submissions = (status == null || status.isBlank())
                ? submissionRepository.findAll()
                : submissionRepository.findByStatus(SubmissionStatus.valueOf(status.toUpperCase()));
        return submissions.stream().map(SubmissionResponse::from).toList();
    }

    private Team getTeamLedBy(User user) {
        TeamMember membership = teamMemberRepository.findByUser(user)
                .orElseThrow(() -> new BadRequestException("You are not part of any team"));
        Team team = membership.getTeam();
        if (!team.getTeamLead().getId().equals(user.getId())) {
            throw new ForbiddenException("Only the team lead can create or edit a submission");
        }
        return team;
    }

    private void ensureTeamHasProblem(Team team) {
        if (team.getProblemStatement() == null) {
            throw new InvalidSubmissionException("Team must have a problem statement before submitting");
        }
    }

    private void validateOwnership(Submission submission, User currentUser) {
        Team team = submission.getTeam();
        boolean isMember = teamMemberRepository.findByUser(currentUser)
                .map(tm -> tm.getTeam().getId().equals(team.getId()))
                .orElse(false);
        if (!isMember) {
            throw new ForbiddenException("You cannot modify another team's submission");
        }
    }

    private void ensureDeadlineNotPassed() {
        if (isDeadlinePassed()) {
            throw new DeadlinePassedException("Submission deadline has passed");
        }
    }

    private boolean isDeadlinePassed() {
        List<Event> events = eventRepository.findAll();
        if (events.isEmpty()) {
            return false; // no configured deadline yet
        }
        LocalDateTime now = LocalDateTime.now();
        // If ANY event's deadline is still open, allow submission.
        return events.stream().noneMatch(e -> now.isBefore(e.getSubmissionDeadline()));
    }

    private Submission getOrThrow(Long id) {
        return submissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found with id: " + id));
    }
}
