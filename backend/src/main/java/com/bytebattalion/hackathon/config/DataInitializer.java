package com.bytebattalion.hackathon.config;

import com.bytebattalion.hackathon.entity.*;
import com.bytebattalion.hackathon.enums.Role;
import com.bytebattalion.hackathon.enums.TeamMemberRole;
import com.bytebattalion.hackathon.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds the database with sample data so the API is immediately demoable.
 * Sample credentials are documented in the README.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final ProblemStatementRepository problemStatementRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Sample data already present. Skipping DataInitializer.");
            return;
        }

        log.info("Seeding sample data for Byte Battalion hackathon platform...");

        User admin = userRepository.save(User.builder()
                .name("Ava Organizer")
                .email("admin@bytebattalion.com")
                .password(passwordEncoder.encode("Admin@123"))
                .collegeOrCompany("Codegnan Vizag")
                .skills("Event Management")
                .role(Role.ADMIN)
                .build());

        User judge1 = userRepository.save(User.builder()
                .name("Dr. Ray Judge")
                .email("judge1@bytebattalion.com")
                .password(passwordEncoder.encode("Judge@123"))
                .collegeOrCompany("Industry Expert")
                .skills("System Design, AI")
                .role(Role.JUDGE)
                .build());

        User judge2 = userRepository.save(User.builder()
                .name("Priya Mentor")
                .email("judge2@bytebattalion.com")
                .password(passwordEncoder.encode("Judge@123"))
                .collegeOrCompany("Industry Expert")
                .skills("Product, UI/UX")
                .role(Role.JUDGE)
                .build());

        User p1 = userRepository.save(User.builder()
                .name("Arjun Rao")
                .email("arjun@bytebattalion.com")
                .password(passwordEncoder.encode("Participant@123"))
                .collegeOrCompany("Codegnan Vizag")
                .skills("Java, Spring Boot")
                .role(Role.TEAM_LEAD)
                .build());

        User p2 = userRepository.save(User.builder()
                .name("Sneha Patel")
                .email("sneha@bytebattalion.com")
                .password(passwordEncoder.encode("Participant@123"))
                .collegeOrCompany("Codegnan Vizag")
                .skills("React, CSS")
                .role(Role.PARTICIPANT)
                .build());

        User p3 = userRepository.save(User.builder()
                .name("Karthik Iyer")
                .email("karthik@bytebattalion.com")
                .password(passwordEncoder.encode("Participant@123"))
                .collegeOrCompany("Andhra University")
                .skills("Python, ML")
                .role(Role.TEAM_LEAD)
                .build());

        User p4 = userRepository.save(User.builder()
                .name("Divya Menon")
                .email("divya@bytebattalion.com")
                .password(passwordEncoder.encode("Participant@123"))
                .collegeOrCompany("Andhra University")
                .skills("Node.js, MongoDB")
                .role(Role.PARTICIPANT)
                .build());

        User p5 = userRepository.save(User.builder()
                .name("Rohan Gupta")
                .email("rohan@bytebattalion.com")
                .password(passwordEncoder.encode("Participant@123"))
                .collegeOrCompany("GITAM Vizag")
                .skills("Flutter, Firebase")
                .role(Role.PARTICIPANT)
                .build());

        ProblemStatement ps1 = problemStatementRepository.save(ProblemStatement.builder()
                .title("Smart Hackathon Management Platform")
                .description("Build a platform that streamlines registration, team formation, submissions and judging for tech events.")
                .track("WEB")
                .difficulty("MEDIUM")
                .active(true)
                .build());

        ProblemStatement ps2 = problemStatementRepository.save(ProblemStatement.builder()
                .title("AI-Powered Resume Screener")
                .description("Use AI/ML to screen and rank resumes against a job description automatically.")
                .track("AI")
                .difficulty("HARD")
                .active(true)
                .build());

        Team teamAlpha = teamRepository.save(Team.builder()
                .teamName("Byte Warriors")
                .teamCode("TEAM-ALPHA1")
                .teamLead(p1)
                .problemStatement(ps1)
                .maxSize(4)
                .build());
        teamMemberRepository.save(TeamMember.builder().team(teamAlpha).user(p1).memberRole(TeamMemberRole.LEAD).build());
        teamMemberRepository.save(TeamMember.builder().team(teamAlpha).user(p2).memberRole(TeamMemberRole.MEMBER).build());

        Team teamBeta = teamRepository.save(Team.builder()
                .teamName("Code Masters")
                .teamCode("TEAM-BETA01")
                .teamLead(p3)
                .problemStatement(ps2)
                .maxSize(4)
                .build());
        teamMemberRepository.save(TeamMember.builder().team(teamBeta).user(p3).memberRole(TeamMemberRole.LEAD).build());
        teamMemberRepository.save(TeamMember.builder().team(teamBeta).user(p4).memberRole(TeamMemberRole.MEMBER).build());
        teamMemberRepository.save(TeamMember.builder().team(teamBeta).user(p5).memberRole(TeamMemberRole.MEMBER).build());

        log.info("========================================================");
        log.info(" Sample data seeded successfully!");
        log.info(" ADMIN      : admin@bytebattalion.com / Admin@123");
        log.info(" JUDGE 1    : judge1@bytebattalion.com / Judge@123");
        log.info(" JUDGE 2    : judge2@bytebattalion.com / Judge@123");
        log.info(" TEAM LEAD  : arjun@bytebattalion.com / Participant@123");
        log.info(" PARTICIPANT: sneha@bytebattalion.com / Participant@123");
        log.info("========================================================");
    }
}
