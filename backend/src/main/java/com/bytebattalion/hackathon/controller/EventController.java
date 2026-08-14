package com.bytebattalion.hackathon.controller;

import com.bytebattalion.hackathon.dto.request.EventRequest;
import com.bytebattalion.hackathon.dto.response.EventResponse;
import com.bytebattalion.hackathon.service.EventService;
import com.bytebattalion.hackathon.util.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
@Tag(name = "Events", description = "Hackathon event and deadline management")
public class EventController {

    private final EventService eventService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<EventResponse> create(@Valid @RequestBody EventRequest request) {
        return ApiResponse.success("Event created successfully", eventService.create(request));
    }

    @GetMapping
    public ApiResponse<List<EventResponse>> getAll() {
        return ApiResponse.success("Events fetched successfully", eventService.getAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<EventResponse> getById(@PathVariable Long id) {
        return ApiResponse.success("Event fetched successfully", eventService.getById(id));
    }

    @PutMapping("/{id}")
    public ApiResponse<EventResponse> update(@PathVariable Long id, @Valid @RequestBody EventRequest request) {
        return ApiResponse.success("Event updated successfully", eventService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        eventService.delete(id);
        return ApiResponse.success("Event deleted successfully");
    }
}
