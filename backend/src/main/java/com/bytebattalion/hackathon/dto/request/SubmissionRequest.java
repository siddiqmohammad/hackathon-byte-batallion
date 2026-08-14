package com.bytebattalion.hackathon.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class SubmissionRequest {

    @NotBlank(message = "Repository URL is required")
    @Pattern(
            regexp = "^(https?://).+",
            message = "Repository URL must be a valid URL starting with http:// or https://"
    )
    private String repositoryUrl;

    @NotBlank(message = "Description is required")
    private String description;

    @Pattern(
            regexp = "^(https?://).*$",
            message = "Demo URL must be a valid URL starting with http:// or https://"
    )
    private String demoUrl;
}
