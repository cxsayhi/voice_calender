package com.example.voicecalendar.web;

import com.example.voicecalendar.calendar.CalendarEventService;
import com.example.voicecalendar.web.dto.CalendarEventResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/events")
public class CalendarEventController {

    private final CalendarEventService calendarEventService;

    public CalendarEventController(CalendarEventService calendarEventService) {
        this.calendarEventService = calendarEventService;
    }

    @GetMapping
    public List<CalendarEventResponse> list(
            @RequestParam(defaultValue = "default") String userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        LocalDate today = LocalDate.now();
        LocalDateTime start = (from == null ? today.minusDays(7) : from).atStartOfDay();
        LocalDateTime end = (to == null ? today.plusDays(30) : to).atTime(LocalTime.MAX);
        return calendarEventService.list(userId, start, end).stream()
                .map(CalendarEventResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public CalendarEventResponse get(@PathVariable String id) {
        return CalendarEventResponse.from(calendarEventService.get(id));
    }

    @DeleteMapping("/{id}")
    public void cancel(@PathVariable String id) {
        calendarEventService.cancel(id);
    }
}
