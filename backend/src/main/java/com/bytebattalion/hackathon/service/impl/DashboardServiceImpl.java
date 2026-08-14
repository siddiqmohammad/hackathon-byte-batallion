package com.bytebattalion.hackathon.service.impl;

import com.bytebattalion.hackathon.dto.response.DashboardResponse;
import com.bytebattalion.hackathon.enums.Role;
import com.bytebattalion.hackathon.enums.SubmissionStatus;
import com.bytebattalion.hackathon.repository.SubmissionRepository;
import com.bytebattalion.hackathon.repository.TeamRepository;
import com.bytebattalion.hackathon.repository.UserRepository;
import com.bytebattalion.hackathon.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final SubmissionRepository submissionRepository;

    @Override
    public DashboardResponse getDashboardStats() {
        long totalParticipants = userRepository.countByRole(Role.PARTICIPANT) + userRepository.countByRole(Role.TEAM_LEAD);
        long totalTeams = teamRepository.count();
        long totalSubmissions = submissionRepository.count();
        long totalJudges = userRepository.countByRole(Role.JUDGE);
        long submittedProjects = submissionRepository.countByStatus(SubmissionStatus.SUBMITTED)
                + submissionRepository.countByStatus(SubmissionStatus.EVALUATED)
                + submissionRepository.countByStatus(SubmissionStatus.UNDER_REVIEW);
        long evaluatedSubmissions = submissionRepository.countByStatus(SubmissionStatus.EVALUATED);
        long pendingSubmissions = submissionRepository.countByStatus(SubmissionStatus.DRAFT);

        return DashboardResponse.builder()
                .totalParticipants(totalParticipants)
                .totalTeams(totalTeams)
                .totalSubmissions(totalSubmissions)
                .totalJudges(totalJudges)
                .submittedProjects(submittedProjects)
                .pendingSubmissions(pendingSubmissions)
                .evaluatedSubmissions(evaluatedSubmissions)
                .build();
    }
}
