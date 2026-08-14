package com.bytebattalion.hackathon.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TeamJoinRequest {
    @NotBlank(message = "Team code is required")
    private String teamCode;
}
