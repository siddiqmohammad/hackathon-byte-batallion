package com.bytebattalion.hackathon.service;

import com.bytebattalion.hackathon.dto.request.JudgeAssignRequest;
import com.bytebattalion.hackathon.dto.response.SubmissionResponse;
import com.bytebattalion.hackathon.entity.User;

import java.util.List;

public interface JudgeService {
    void assignJudge(JudgeAssignRequest request);
    List<SubmissionResponse> getAssignedSubmissions(User judge);
}
