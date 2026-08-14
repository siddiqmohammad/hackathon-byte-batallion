package com.bytebattalion.hackathon.service.impl;

import com.bytebattalion.hackathon.dto.response.LeaderboardEntryResponse;
import com.bytebattalion.hackathon.entity.Score;
import com.bytebattalion.hackathon.entity.Team;
import com.bytebattalion.hackathon.entity.Submission;
import com.bytebattalion.hackathon.repository.ScoreRepository;
import com.bytebattalion.hackathon.repository.SubmissionRepository;
import com.bytebattalion.hackathon.repository.TeamRepository;
import com.bytebattalion.hackathon.service.LeaderboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LeaderboardServiceImpl implements LeaderboardService {

    private final TeamRepository teamRepository;
    private final SubmissionRepository submissionRepository;
    private final ScoreRepository scoreRepository;

    @Override
    @Transactional(readOnly = true)
    public List<LeaderboardEntryResponse> getLeaderboard(String track, String sort) {

        List<Team> teams = teamRepository.findAll();

        if (track != null && !track.isBlank()) {
            teams = teams.stream()
                    .filter(t -> t.getProblemStatement() != null
                            && track.equalsIgnoreCase(
                                    t.getProblemStatement().getTrack()))
                    .toList();
        }

        List<LeaderboardEntryResponse> entries = new ArrayList<>();

        for (Team team : teams) {

            Optional<Submission> submissionOpt =
                    submissionRepository.findByTeam(team);

            double averageScore = 0.0;
            int numJudges = 0;
            String submissionStatus = "NOT_SUBMITTED";

            if (submissionOpt.isPresent()) {

                Submission submission = submissionOpt.get();

                submissionStatus = submission.getStatus().name();

                List<Score> scores =
                        scoreRepository.findBySubmission(submission);

                numJudges = scores.size();

                if (numJudges > 0) {

                    averageScore = scores.stream()
                            .mapToDouble(Score::getAverageScore)
                            .average()
                            .orElse(0.0);

                    averageScore =
                            Math.round(averageScore * 100.0) / 100.0;
                }
            }

            entries.add(
                    LeaderboardEntryResponse.builder()
                            .teamId(team.getId())
                            .teamName(team.getTeamName())
                            .problemStatementTitle(
                                    team.getProblemStatement() != null
                                            ? team.getProblemStatement().getTitle()
                                            : null)
                            .track(
                                    team.getProblemStatement() != null
                                            ? team.getProblemStatement().getTrack()
                                            : null)
                            .averageScore(averageScore)
                            .numberOfJudges(numJudges)
                            .submissionStatus(submissionStatus)
                            .build()
            );
        }

        Comparator<LeaderboardEntryResponse> comparator =
                Comparator.comparingDouble(
                        LeaderboardEntryResponse::getAverageScore);

        comparator = "asc".equalsIgnoreCase(sort)
                ? comparator
                : comparator.reversed();

        entries = entries.stream()
                .sorted(comparator)
                .toList();

        // Assign ranks, handling ties.
        List<LeaderboardEntryResponse> ranked = new ArrayList<>();

        int rank = 0;
        Double previousScore = null;
        int position = 0;

        for (LeaderboardEntryResponse entry : entries) {

            position++;

            if (previousScore == null
                    || Double.compare(
                            previousScore,
                            entry.getAverageScore()) != 0) {

                rank = position;
            }

            entry.setRank(rank);
            previousScore = entry.getAverageScore();

            ranked.add(entry);
        }

        return ranked;
    }
}