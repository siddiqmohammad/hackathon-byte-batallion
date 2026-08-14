package com.bytebattalion.hackathon.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TeamCreateRequest {

    @NotBlank(message = "Team name is required")
    private String teamName;
}
