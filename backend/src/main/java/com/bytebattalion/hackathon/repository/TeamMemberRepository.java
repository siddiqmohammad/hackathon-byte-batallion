package com.bytebattalion.hackathon.repository;

import com.bytebattalion.hackathon.entity.Team;
import com.bytebattalion.hackathon.entity.TeamMember;
import com.bytebattalion.hackathon.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeamMemberRepository extends JpaRepository<TeamMember, Long> {
    Optional<TeamMember> findByUser(User user);
    boolean existsByUser(User user);
    List<TeamMember> findByTeam(Team team);
    long countByTeam(Team team);
    void deleteByUserAndTeam(User user, Team team);
}
