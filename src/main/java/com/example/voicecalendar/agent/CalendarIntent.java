package com.example.voicecalendar.agent;

import java.time.LocalDateTime;

public record CalendarIntent(
        AgentAction action,
        String title,
        LocalDateTime startTime,
        LocalDateTime endTime,
        LocalDateTime remindAt,
        String sourceText
) {
}
