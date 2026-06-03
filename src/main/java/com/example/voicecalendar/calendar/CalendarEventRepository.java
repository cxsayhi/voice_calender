package com.example.voicecalendar.calendar;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CalendarEventRepository extends JpaRepository<CalendarEvent, String> {

    List<CalendarEvent> findByUserIdAndStartTimeBetweenOrderByStartTimeAsc(
            String userId,
            LocalDateTime from,
            LocalDateTime to
    );

    List<CalendarEvent> findByStatusAndRemindAtAfter(EventStatus status, LocalDateTime remindAt);
}
