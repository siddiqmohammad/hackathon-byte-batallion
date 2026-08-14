package com.bytebattalion.hackathon.controller;

import com.bytebattalion.hackathon.dto.request.SubmissionRequest;
import com.bytebattalion.hackathon.dto.response.SubmissionResponse;
import com.bytebattalion.hackathon.security.SecurityUser;
import com.bytebattalion.hackathon.service.SubmissionService;
import com.bytebattalion.hackathon.util.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/submissions")
@RequiredArgsConstructor
@Tag(name = "Submissions", description = "Team project submission lifecycle")
public class SubmissionController {

    private final SubmissionService submissionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<SubmissionResponse> create(@Valid @RequestBody SubmissionRequest request,
                                                   @AuthenticationPrincipal SecurityUser currentUser) {
        return ApiResponse.success("Submission draft saved successfully",
                submissionService.createOrUpdateDraft(request, currentUser.getUser()));
    }

    @GetMapping("/{id}")
    public ApiResponse<SubmissionResponse> getById(@PathVariable Long id) {
        return ApiResponse.success("Submission fetched successfully", submissionService.getById(id));
    }

    @GetMapping("/team/{teamId}")
    public ApiResponse<SubmissionResponse> getByTeam(@PathVariable Long teamId) {
        return ApiResponse.success("Submission fetched successfully", submissionService.getByTeam(teamId));
    }

    @GetMapping
    public ApiResponse<List<SubmissionResponse>> getAll(@RequestParam(required = false) String status) {
        return ApiResponse.success("Submissions fetched successfully", submissionService.getAll(status));
    }

    @PutMapping("/{id}")
    public ApiResponse<SubmissionResponse> update(@PathVariable Long id,
                                                   @Valid @RequestBody SubmissionRequest request,
                                                   @AuthenticationPrincipal SecurityUser currentUser) {
        return ApiResponse.success("Submission updated successfully",
                submissionService.update(id, request, currentUser.getUser()));
    }

    @PostMapping("/{id}/final-submit")
    public ApiResponse<SubmissionResponse> finalSubmit(@PathVariable Long id,
                                                         @AuthenticationPrincipal SecurityUser currentUser) {
        return ApiResponse.success("Final submission completed successfully",
                submissionService.finalSubmit(id, currentUser.getUser()));
    }
}
