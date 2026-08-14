package com.bytebattalion.hackathon.service;

import com.bytebattalion.hackathon.dto.request.ScoreRequest;
import com.bytebattalion.hackathon.dto.response.ScoreResponse;
import com.bytebattalion.hackathon.entity.User;

import java.util.List;

public interface ScoreService {
    ScoreResponse submitScore(Long submissionId, ScoreRequest request, User judge);
    List<ScoreResponse> getScoresForSubmission(Long submissionId);
}
