package com.bytebattalion.hackathon.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "scores",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"submission_id", "judge_id"}
    )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Score {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submission_id", nullable = false)
    private Submission submission;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "judge_id", nullable = false)
    private User judge;

    @Min(0)
    @Max(10)
    @Column(name = "innovation_score", nullable = false)
    private Integer innovationScore;

    @Min(0)
    @Max(10)
    @Column(name = "technical_score", nullable = false)
    private Integer technicalScore;

    @Min(0)
    @Max(10)
    @Column(name = "uiux_score", nullable = false)
    private Integer uiuxScore;

    @Min(0)
    @Max(10)
    @Column(name = "problem_solving_score", nullable = false)
    private Integer problemSolvingScore;

    @Min(0)
    @Max(10)
    @Column(name = "presentation_score", nullable = false)
    private Integer presentationScore;

    @Column(name = "total_score", nullable = false)
    private Integer totalScore;

    @Column(name = "average_score", nullable = false)
    private Double averageScore;

    @Column(length = 1000)
    private String comments;

    // Automatically stores the current date and time
    // when the score is created
    @CreationTimestamp
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "evaluated_at", nullable = false, updatable = false)
    private LocalDateTime evaluatedAt;
}