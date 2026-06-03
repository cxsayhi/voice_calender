package com.example.voicecalendar.web.dto;

import com.example.voicecalendar.calendar.CalendarEvent;
import com.example.voicecalendar.calendar.EventSourceType;
import com.example.voicecalendar.calendar.EventStatus;
import java.time.LocalDateTime;

public record CalendarEventResponse(
        String id,
        String userId,
        String title,
        LocalDateTime startTime,
        LocalDateTime endTime,
        LocalDateTime remindAt,
        EventSourceType sourceType,
        EventStatus status,
        String sourceText,
        LocalDateTime remindedAt
) {

    public static CalendarEventResponse from(CalendarEvent event) {
        return new CalendarEventResponse(
                event.getId(),
                event.getUserId(),
                event.getTitle(),
                event.getStartTime(),
                event.getEndTime(),
                event.getRemindAt(),
                event.getSourceType(),
                event.getStatus(),
                event.getSourceText(),
                event.getRemindedAt()
        );
    }
}
