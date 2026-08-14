package com.bytebattalion.hackathon.controller;

import com.bytebattalion.hackathon.dto.request.ProblemStatementRequest;
import com.bytebattalion.hackathon.dto.response.ProblemStatementResponse;
import com.bytebattalion.hackathon.service.ProblemStatementService;
import com.bytebattalion.hackathon.util.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/problems")
@RequiredArgsConstructor
@Tag(name = "Problem Statements", description = "Manage hackathon tracks/problem statements")
public class ProblemStatementController {

    private final ProblemStatementService problemStatementService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ProblemStatementResponse> create(@Valid @RequestBody ProblemStatementRequest request) {
        return ApiResponse.success("Problem statement created successfully", problemStatementService.create(request));
    }

    @GetMapping
    public ApiResponse<List<ProblemStatementResponse>> getAll(@RequestParam(required = false) String track) {
        return ApiResponse.success("Problem statements fetched successfully", problemStatementService.getAll(track));
    }

    @GetMapping("/{id}")
    public ApiResponse<ProblemStatementResponse> getById(@PathVariable Long id) {
        return ApiResponse.success("Problem statement fetched successfully", problemStatementService.getById(id));
    }

    @PutMapping("/{id}")
    public ApiResponse<ProblemStatementResponse> update(@PathVariable Long id, @Valid @RequestBody ProblemStatementRequest request) {
        return ApiResponse.success("Problem statement updated successfully", problemStatementService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        problemStatementService.delete(id);
        return ApiResponse.success("Problem statement deleted successfully");
    }
}
