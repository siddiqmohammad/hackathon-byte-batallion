package com.bytebattalion.hackathon.dto.response;

import com.bytebattalion.hackathon.entity.Event;
import com.bytebattalion.hackathon.enums.EventStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventResponse {
    private Long id;
    private String name;
    private String description;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private LocalDateTime submissionDeadline;
    private EventStatus status;

    public static EventResponse from(Event e) {
        return EventResponse.builder()
                .id(e.getId())
                .name(e.getName())
                .description(e.getDescription())
                .startDate(e.getStartDate())
                .endDate(e.getEndDate())
                .submissionDeadline(e.getSubmissionDeadline())
                .status(e.getStatus())
                .build();
    }
}
