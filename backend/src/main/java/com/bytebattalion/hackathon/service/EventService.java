package com.bytebattalion.hackathon.service;

import com.bytebattalion.hackathon.dto.request.EventRequest;
import com.bytebattalion.hackathon.dto.response.EventResponse;
import com.bytebattalion.hackathon.entity.Event;

import java.util.List;
import java.util.Optional;

public interface EventService {
    EventResponse create(EventRequest request);
    List<EventResponse> getAll();
    EventResponse getById(Long id);
    EventResponse update(Long id, EventRequest request);
    void delete(Long id);
    Optional<Event> getActiveEvent();
}
