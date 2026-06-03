package com.example.voicecalendar.agent;

import java.time.Clock;

public interface CalendarIntentParser {

    CalendarIntent parse(String text, Clock clock);
}
