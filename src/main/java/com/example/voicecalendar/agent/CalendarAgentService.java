package com.example.voicecalendar.agent;

import com.example.voicecalendar.calendar.CalendarEvent;
import com.example.voicecalendar.calendar.CalendarEventService;
import com.example.voicecalendar.calendar.EventSourceType;
import com.example.voicecalendar.config.AppProperties;
import com.example.voicecalendar.web.dto.AgentInteractionResponse;
import com.example.voicecalendar.web.dto.CalendarEventResponse;
import java.time.Clock;
import org.springframework.stereotype.Service;

@Service
public class CalendarAgentService {

    private final CalendarIntentParser parser;
    private final CalendarEventService calendarEventService;
    private final AppProperties appProperties;

    public CalendarAgentService(
            CalendarIntentParser parser,
            CalendarEventService calendarEventService,
            AppProperties appProperties
    ) {
        this.parser = parser;
        this.calendarEventService = calendarEventService;
        this.appProperties = appProperties;
    }

    public AgentInteractionResponse handle(String userId, String content, EventSourceType sourceType) {
        Clock clock = Clock.system(appProperties.getTimeZone());
        CalendarIntent intent = parser.parse(content, clock);
        CalendarEvent event = calendarEventService.createFromIntent(userId, intent, sourceType);
        return new AgentInteractionResponse(
                intent.sourceText(),
                "已为你添加日历提醒：" + event.getTitle(),
                intent.action(),
                CalendarEventResponse.from(event)
        );
    }
}
