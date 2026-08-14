package com.bytebattalion.hackathon.service;

import com.bytebattalion.hackathon.dto.request.ProblemStatementRequest;
import com.bytebattalion.hackathon.dto.response.ProblemStatementResponse;

import java.util.List;

public interface ProblemStatementService {
    ProblemStatementResponse create(ProblemStatementRequest request);
    List<ProblemStatementResponse> getAll(String track);
    ProblemStatementResponse getById(Long id);
    ProblemStatementResponse update(Long id, ProblemStatementRequest request);
    void delete(Long id);
}
