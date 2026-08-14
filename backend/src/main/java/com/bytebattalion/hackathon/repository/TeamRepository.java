package com.bytebattalion.hackathon.repository;

import com.bytebattalion.hackathon.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeamRepository extends JpaRepository<Team, Long> {
    Optional<Team> findByTeamCode(String teamCode);
    boolean existsByTeamCode(String teamCode);
    List<Team> findByTeamNameContainingIgnoreCase(String search);
    List<Team> findByProblemStatement_Track(String track);
}
