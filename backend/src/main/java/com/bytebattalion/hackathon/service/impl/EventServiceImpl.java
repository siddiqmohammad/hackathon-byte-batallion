package com.bytebattalion.hackathon.service.impl;

import com.bytebattalion.hackathon.dto.request.EventRequest;
import com.bytebattalion.hackathon.dto.response.EventResponse;
import com.bytebattalion.hackathon.entity.Event;
import com.bytebattalion.hackathon.enums.EventStatus;
import com.bytebattalion.hackathon.exception.BadRequestException;
import com.bytebattalion.hackathon.exception.ResourceNotFoundException;
import com.bytebattalion.hackathon.repository.EventRepository;
import com.bytebattalion.hackathon.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;

    @Override
    public EventResponse create(EventRequest request) {
        validateDates(request);
        Event event = Event.builder()
                .name(request.getName())
                .description(request.getDescription())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .submissionDeadline(request.getSubmissionDeadline())
                .status(EventStatus.UPCOMING)
                .build();
        return EventResponse.from(eventRepository.save(event));
    }

    @Override
    public List<EventResponse> getAll() {
        return eventRepository.findAll().stream().map(EventResponse::from).toList();
    }

    @Override
    public EventResponse getById(Long id) {
        return EventResponse.from(getOrThrow(id));
    }

    @Override
    public EventResponse update(Long id, EventRequest request) {
        validateDates(request);
        Event event = getOrThrow(id);
        event.setName(request.getName());
        event.setDescription(request.getDescription());
        event.setStartDate(request.getStartDate());
        event.setEndDate(request.getEndDate());
        event.setSubmissionDeadline(request.getSubmissionDeadline());
        return EventResponse.from(eventRepository.save(event));
    }

    @Override
    public void delete(Long id) {
        Event event = getOrThrow(id);
        eventRepository.delete(event);
    }

    @Override
    public Optional<Event> getActiveEvent() {
        LocalDateTime now = LocalDateTime.now();
        return eventRepository.findAll().stream()
                .filter(e -> !now.isBefore(e.getStartDate()) && !now.isAfter(e.getEndDate()))
                .findFirst();
    }

    private void validateDates(EventRequest request) {
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new BadRequestException("End date cannot be before start date");
        }
        if (request.getSubmissionDeadline().isBefore(request.getStartDate())) {
            throw new BadRequestException("Submission deadline cannot be before start date");
        }
    }

    private Event getOrThrow(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));
    }
}
