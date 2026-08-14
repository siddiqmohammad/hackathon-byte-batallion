package com.bytebattalion.hackathon.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class JudgeAssignRequest {

    @NotNull(message = "Judge id is required")
    private Long judgeId;

    @NotNull(message = "Submission id is required")
    private Long submissionId;
}
