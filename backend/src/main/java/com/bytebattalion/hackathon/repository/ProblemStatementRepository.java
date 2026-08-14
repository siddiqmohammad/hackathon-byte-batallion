package com.bytebattalion.hackathon.repository;

import com.bytebattalion.hackathon.entity.ProblemStatement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProblemStatementRepository extends JpaRepository<ProblemStatement, Long> {
    List<ProblemStatement> findByActiveTrue();
    List<ProblemStatement> findByTrackIgnoreCase(String track);
}
