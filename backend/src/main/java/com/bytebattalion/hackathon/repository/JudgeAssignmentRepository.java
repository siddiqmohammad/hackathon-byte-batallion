package com.bytebattalion.hackathon.repository;

import com.bytebattalion.hackathon.entity.JudgeAssignment;
import com.bytebattalion.hackathon.entity.Submission;
import com.bytebattalion.hackathon.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JudgeAssignmentRepository extends JpaRepository<JudgeAssignment, Long> {
    boolean existsByJudgeAndSubmission(User judge, Submission submission);
    List<JudgeAssignment> findByJudge(User judge);
    Optional<JudgeAssignment> findByJudgeAndSubmission(User judge, Submission submission);
}
