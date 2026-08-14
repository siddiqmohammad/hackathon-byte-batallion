package com.bytebattalion.hackathon.service;

import com.bytebattalion.hackathon.dto.request.ScoreRequest;
import com.bytebattalion.hackathon.dto.response.ScoreResponse;
import com.bytebattalion.hackathon.entity.Submission;
import com.bytebattalion.hackathon.entity.User;
import com.bytebattalion.hackathon.enums.Role;
import com.bytebattalion.hackathon.enums.SubmissionStatus;
import com.bytebattalion.hackathon.repository.JudgeAssignmentRepository;
import com.bytebattalion.hackathon.repository.ScoreRepository;
import com.bytebattalion.hackathon.repository.SubmissionRepository;
import com.bytebattalion.hackathon.service.impl.ScoreServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ScoreServiceImplTest {

    @Mock private ScoreRepository scoreRepository;
    @Mock private SubmissionRepository submissionRepository;
    @Mock private JudgeAssignmentRepository judgeAssignmentRepository;

    @InjectMocks
    private ScoreServiceImpl scoreService;

    private User judge;
    private Submission submission;

    @BeforeEach
    void setUp() {
        judge = User.builder().id(1L).name("Judge One").email("j1@test.com").role(Role.JUDGE).build();
        User lead = User.builder().id(2L).name("Lead").email("lead@test.com").role(Role.TEAM_LEAD).build();
        com.bytebattalion.hackathon.entity.Team team = com.bytebattalion.hackathon.entity.Team.builder()
                .id(10L).teamName("Team X").teamCode("CODE1").teamLead(lead).build();
        submission = Submission.builder().id(100L).team(team).status(SubmissionStatus.SUBMITTED)
                .repositoryUrl("https://github.com/x/y").build();
    }

    @Test
    void submitScore_calculatesTotalAndAverageCorrectly() {
        when(submissionRepository.findById(100L)).thenReturn(Optional.of(submission));
        when(judgeAssignmentRepository.existsByJudgeAndSubmission(judge, submission)).thenReturn(true);
        when(scoreRepository.existsBySubmissionAndJudge(submission, judge)).thenReturn(false);
        when(scoreRepository.save(any())).thenAnswer((InvocationOnMock inv) -> inv.getArgument(0));

        ScoreRequest request = new ScoreRequest();
        request.setInnovationScore(8);
        request.setTechnicalScore(9);
        request.setUiuxScore(8);
        request.setProblemSolvingScore(9);
        request.setPresentationScore(8);

        ScoreResponse response = scoreService.submitScore(100L, request, judge);

        assertEquals(42, response.getTotalScore());
        assertEquals(8.4, response.getAverageScore(), 0.001);
    }

    @Test
    void submitScore_rejectsUnassignedJudge() {
        when(submissionRepository.findById(100L)).thenReturn(Optional.of(submission));
        when(judgeAssignmentRepository.existsByJudgeAndSubmission(judge, submission)).thenReturn(false);

        ScoreRequest request = new ScoreRequest();
        request.setInnovationScore(5);
        request.setTechnicalScore(5);
        request.setUiuxScore(5);
        request.setProblemSolvingScore(5);
        request.setPresentationScore(5);

        assertThrows(com.bytebattalion.hackathon.exception.ForbiddenException.class,
                () -> scoreService.submitScore(100L, request, judge));
    }
}
