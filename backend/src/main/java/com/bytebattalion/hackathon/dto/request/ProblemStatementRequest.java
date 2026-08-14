package com.bytebattalion.hackathon.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ProblemStatementRequest {

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Description is required")
    private String description;

    private String track;

    private String difficulty;

    private Boolean active;
}
