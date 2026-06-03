package com.example.voicecalendar.web.dto;

import com.example.voicecalendar.agent.AgentAction;

public record AgentInteractionResponse(
        String inputText,
        String reply,
        AgentAction action,
        CalendarEventResponse event
) {
}
