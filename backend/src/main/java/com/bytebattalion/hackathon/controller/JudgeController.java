package com.bytebattalion.hackathon.controller;

import com.bytebattalion.hackathon.dto.request.JudgeAssignRequest;
import com.bytebattalion.hackathon.dto.response.SubmissionResponse;
import com.bytebattalion.hackathon.security.SecurityUser;
import com.bytebattalion.hackathon.service.JudgeService;
import com.bytebattalion.hackathon.util.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/judges")
@RequiredArgsConstructor
@Tag(name = "Judges", description = "Judge assignment and assigned submissions")
public class JudgeController {

    private final JudgeService judgeService;

    @PostMapping("/assign")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Void> assign(@Valid @RequestBody JudgeAssignRequest request) {
        judgeService.assignJudge(request);
        return ApiResponse.success("Judge assigned successfully");
    }

    @GetMapping("/assigned-submissions")
    public ApiResponse<List<SubmissionResponse>> getAssignedSubmissions(@AuthenticationPrincipal SecurityUser currentUser) {
        return ApiResponse.success("Assigned submissions fetched successfully",
                judgeService.getAssignedSubmissions(currentUser.getUser()));
    }
}
