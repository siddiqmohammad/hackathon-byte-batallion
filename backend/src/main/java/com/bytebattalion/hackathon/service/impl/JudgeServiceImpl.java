package com.bytebattalion.hackathon.service.impl;
import org.springframework.transaction.annotation.Transactional;
import com.bytebattalion.hackathon.dto.request.JudgeAssignRequest;
import com.bytebattalion.hackathon.dto.response.SubmissionResponse;
import com.bytebattalion.hackathon.entity.JudgeAssignment;
import com.bytebattalion.hackathon.entity.Submission;
import com.bytebattalion.hackathon.entity.User;
import com.bytebattalion.hackathon.enums.Role;
import com.bytebattalion.hackathon.exception.BadRequestException;
import com.bytebattalion.hackathon.exception.DuplicateResourceException;
import com.bytebattalion.hackathon.exception.ResourceNotFoundException;
import com.bytebattalion.hackathon.repository.JudgeAssignmentRepository;
import com.bytebattalion.hackathon.repository.SubmissionRepository;
import com.bytebattalion.hackathon.repository.UserRepository;
import com.bytebattalion.hackathon.service.JudgeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class JudgeServiceImpl implements JudgeService {

    private final JudgeAssignmentRepository judgeAssignmentRepository;
    private final UserRepository userRepository;
    private final SubmissionRepository submissionRepository;

    @Override
    @Transactional
    public void assignJudge(JudgeAssignRequest request) {
        User judge = userRepository.findById(request.getJudgeId())
                .orElseThrow(() -> new ResourceNotFoundException("Judge not found with id: " + request.getJudgeId()));

        if (judge.getRole() != Role.JUDGE) {
            throw new BadRequestException("Selected user is not a judge");
        }

        Submission submission = submissionRepository.findById(request.getSubmissionId())
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found with id: " + request.getSubmissionId()));

        if (judgeAssignmentRepository.existsByJudgeAndSubmission(judge, submission)) {
            throw new DuplicateResourceException("This judge is already assigned to this submission");
        }

        JudgeAssignment assignment = JudgeAssignment.builder()
                .judge(judge)
                .submission(submission)
                .build();
        judgeAssignmentRepository.save(assignment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubmissionResponse> getAssignedSubmissions(User judge) {
        return judgeAssignmentRepository.findByJudge(judge).stream()
                .map(JudgeAssignment::getSubmission)
                .map(SubmissionResponse::from)
                .toList();
    }
}
