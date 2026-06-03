package com.example.voicecalendar.agent;

import com.example.voicecalendar.config.AppProperties;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class NaturalLanguageCalendarParserTest {

    private final AppProperties properties = new AppProperties();
    private final NaturalLanguageCalendarParser parser = new NaturalLanguageCalendarParser(properties);
    private final Clock clock = Clock.fixed(
            Instant.parse("2026-06-03T10:00:00Z"),
            ZoneId.of("Asia/Shanghai")
    );

    @Test
    void parsesTomorrowMorningReminder() {
        CalendarIntent intent = parser.parse("明天6点提醒我起床", clock);

        assertThat(intent.title()).isEqualTo("起床");
        assertThat(intent.startTime()).isEqualTo(LocalDateTime.of(2026, 6, 4, 6, 0));
        assertThat(intent.remindAt()).isEqualTo(intent.startTime());
    }

    @Test
    void parsesAfternoonAndLeadTime() {
        CalendarIntent intent = parser.parse("6月5日下午3点提前10分钟提醒我开会", clock);

        assertThat(intent.title()).isEqualTo("开会");
        assertThat(intent.startTime()).isEqualTo(LocalDateTime.of(2026, 6, 5, 15, 0));
        assertThat(intent.remindAt()).isEqualTo(LocalDateTime.of(2026, 6, 5, 14, 50));
    }
}
