package com.bytebattalion.hackathon.repository;

import com.bytebattalion.hackathon.entity.Submission;
import com.bytebattalion.hackathon.entity.Team;
import com.bytebattalion.hackathon.enums.SubmissionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    Optional<Submission> findByTeam(Team team);
    List<Submission> findByStatus(SubmissionStatus status);
    long countByStatus(SubmissionStatus status);
}
