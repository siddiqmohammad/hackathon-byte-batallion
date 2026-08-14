package com.bytebattalion.hackathon.service.impl;

import com.bytebattalion.hackathon.dto.request.ProblemStatementRequest;
import com.bytebattalion.hackathon.dto.response.ProblemStatementResponse;
import com.bytebattalion.hackathon.entity.ProblemStatement;
import com.bytebattalion.hackathon.exception.ResourceNotFoundException;
import com.bytebattalion.hackathon.repository.ProblemStatementRepository;
import com.bytebattalion.hackathon.service.ProblemStatementService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProblemStatementServiceImpl implements ProblemStatementService {

    private final ProblemStatementRepository problemStatementRepository;

    @Override
    public ProblemStatementResponse create(ProblemStatementRequest request) {
        ProblemStatement ps = ProblemStatement.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .track(request.getTrack())
                .difficulty(request.getDifficulty())
                .active(request.getActive() == null || request.getActive())
                .build();
        return ProblemStatementResponse.from(problemStatementRepository.save(ps));
    }

    @Override
    public List<ProblemStatementResponse> getAll(String track) {
        List<ProblemStatement> list = (track == null || track.isBlank())
                ? problemStatementRepository.findByActiveTrue()
                : problemStatementRepository.findByTrackIgnoreCase(track);
        return list.stream().map(ProblemStatementResponse::from).toList();
    }

    @Override
    public ProblemStatementResponse getById(Long id) {
        return ProblemStatementResponse.from(getOrThrow(id));
    }

    @Override
    public ProblemStatementResponse update(Long id, ProblemStatementRequest request) {
        ProblemStatement ps = getOrThrow(id);
        ps.setTitle(request.getTitle());
        ps.setDescription(request.getDescription());
        ps.setTrack(request.getTrack());
        ps.setDifficulty(request.getDifficulty());
        if (request.getActive() != null) {
            ps.setActive(request.getActive());
        }
        return ProblemStatementResponse.from(problemStatementRepository.save(ps));
    }

    @Override
    public void delete(Long id) {
        ProblemStatement ps = getOrThrow(id);
        problemStatementRepository.delete(ps);
    }

    private ProblemStatement getOrThrow(Long id) {
        return problemStatementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Problem statement not found with id: " + id));
    }
}
