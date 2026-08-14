package com.bytebattalion.hackathon.repository;

import com.bytebattalion.hackathon.entity.Score;
import com.bytebattalion.hackathon.entity.Submission;
import com.bytebattalion.hackathon.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ScoreRepository extends JpaRepository<Score, Long> {
    boolean existsBySubmissionAndJudge(Submission submission, User judge);
    List<Score> findBySubmission(Submission submission);
    Optional<Score> findBySubmissionAndJudge(Submission submission, User judge);
}
