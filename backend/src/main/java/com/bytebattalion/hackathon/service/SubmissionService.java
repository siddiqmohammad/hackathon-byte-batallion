package com.bytebattalion.hackathon.service;

import com.bytebattalion.hackathon.dto.request.SubmissionRequest;
import com.bytebattalion.hackathon.dto.response.SubmissionResponse;
import com.bytebattalion.hackathon.entity.User;

import java.util.List;

public interface SubmissionService {
    SubmissionResponse createOrUpdateDraft(SubmissionRequest request, User currentUser);
    SubmissionResponse getById(Long id);
    SubmissionResponse getByTeam(Long teamId);
    SubmissionResponse update(Long id, SubmissionRequest request, User currentUser);
    SubmissionResponse finalSubmit(Long id, User currentUser);
    List<SubmissionResponse> getAll(String status);
}
