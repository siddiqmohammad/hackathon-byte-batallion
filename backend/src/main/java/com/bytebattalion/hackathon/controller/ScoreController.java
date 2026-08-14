package com.bytebattalion.hackathon.controller;

import com.bytebattalion.hackathon.dto.request.ScoreRequest;
import com.bytebattalion.hackathon.dto.response.ScoreResponse;
import com.bytebattalion.hackathon.security.SecurityUser;
import com.bytebattalion.hackathon.service.ScoreService;
import com.bytebattalion.hackathon.util.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/scores")
@RequiredArgsConstructor
@Tag(name = "Judging & Scores", description = "Judge evaluation scoring against criteria")
public class ScoreController {

    private final ScoreService scoreService;

    @PostMapping("/submission/{submissionId}")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ScoreResponse> submitScore(@PathVariable Long submissionId,
                                                    @Valid @RequestBody ScoreRequest request,
                                                    @AuthenticationPrincipal SecurityUser currentUser) {
        return ApiResponse.success("Score submitted successfully",
                scoreService.submitScore(submissionId, request, currentUser.getUser()));
    }

    @GetMapping("/submission/{submissionId}")
    public ApiResponse<List<ScoreResponse>> getScores(@PathVariable Long submissionId) {
        return ApiResponse.success("Scores fetched successfully", scoreService.getScoresForSubmission(submissionId));
    }
}
