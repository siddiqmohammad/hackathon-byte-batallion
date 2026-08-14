package com.bytebattalion.hackathon.service.impl;

import com.bytebattalion.hackathon.dto.request.ScoreRequest;
import com.bytebattalion.hackathon.dto.response.ScoreResponse;
import com.bytebattalion.hackathon.entity.Score;
import com.bytebattalion.hackathon.entity.Submission;
import com.bytebattalion.hackathon.entity.User;
import com.bytebattalion.hackathon.enums.SubmissionStatus;
import com.bytebattalion.hackathon.exception.DuplicateResourceException;
import com.bytebattalion.hackathon.exception.ForbiddenException;
import com.bytebattalion.hackathon.exception.ResourceNotFoundException;
import com.bytebattalion.hackathon.repository.JudgeAssignmentRepository;
import com.bytebattalion.hackathon.repository.ScoreRepository;
import com.bytebattalion.hackathon.repository.SubmissionRepository;
import com.bytebattalion.hackathon.service.ScoreService;
import com.bytebattalion.hackathon.notification.NotificationService;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ScoreServiceImpl implements ScoreService {

    private final ScoreRepository scoreRepository;
    private final SubmissionRepository submissionRepository;
    private final JudgeAssignmentRepository judgeAssignmentRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public ScoreResponse submitScore(Long submissionId, ScoreRequest request, User judge) {

        log.info("Score submission attempt: submissionId={}, judgeId={}", submissionId, judge.getId());

        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Submission not found with id: " + submissionId));

        boolean isAssigned =
                judgeAssignmentRepository.existsByJudgeAndSubmission(judge, submission);

        if (!isAssigned) {
            throw new ForbiddenException(
                    "Only assigned judges can score this submission");
        }

        if (scoreRepository.existsBySubmissionAndJudge(submission, judge)) {
            throw new DuplicateResourceException(
                    "You have already evaluated this submission");
        }

        // Backend calculates total and average.
        int total = request.getInnovationScore()
                + request.getTechnicalScore()
                + request.getUiuxScore()
                + request.getProblemSolvingScore()
                + request.getPresentationScore();

        double average = total / 5.0;

        Score score = Score.builder()
                .submission(submission)
                .judge(judge)
                .innovationScore(request.getInnovationScore())
                .technicalScore(request.getTechnicalScore())
                .uiuxScore(request.getUiuxScore())
                .problemSolvingScore(request.getProblemSolvingScore())
                .presentationScore(request.getPresentationScore())
                .totalScore(total)
                .averageScore(average)
                .comments(request.getComments())
                .evaluatedAt(LocalDateTime.now())
                .build();

        score = scoreRepository.save(score);

        submission.setStatus(SubmissionStatus.EVALUATED);
        submissionRepository.save(submission);
        notificationService.create(submission.getTeam().getTeamLead(), "Submission evaluated", "Your team '" + submission.getTeam().getTeamName() + "' submission has been evaluated. Average score: " + average, "SCORE_EVALUATED");
        log.info("Score submitted: scoreId={}, submissionId={}, judgeId={}, average={}", score.getId(), submissionId, judge.getId(), average);

        return ScoreResponse.from(score);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ScoreResponse> getScoresForSubmission(Long submissionId) {

        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Submission not found with id: " + submissionId));

        return scoreRepository.findBySubmission(submission)
                .stream()
                .map(ScoreResponse::from)
                .toList();
    }
}