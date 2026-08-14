package com.bytebattalion.hackathon.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ScoreRequest {

    @NotNull @Min(0) @Max(10)
    private Integer innovationScore;

    @NotNull @Min(0) @Max(10)
    private Integer technicalScore;

    @NotNull @Min(0) @Max(10)
    private Integer uiuxScore;

    @NotNull @Min(0) @Max(10)
    private Integer problemSolvingScore;

    @NotNull @Min(0) @Max(10)
    private Integer presentationScore;

    private String comments;
}
