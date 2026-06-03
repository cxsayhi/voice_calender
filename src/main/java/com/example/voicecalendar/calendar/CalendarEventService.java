package com.example.voicecalendar.calendar;

import com.example.voicecalendar.agent.CalendarIntent;
import com.example.voicecalendar.reminder.ReminderSchedulerService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CalendarEventService {

    private final CalendarEventRepository repository;
    private final ReminderSchedulerService reminderSchedulerService;

    public CalendarEventService(
            CalendarEventRepository repository,
            ReminderSchedulerService reminderSchedulerService
    ) {
        this.repository = repository;
        this.reminderSchedulerService = reminderSchedulerService;
    }

    @Transactional
    public CalendarEvent createFromIntent(String userId, CalendarIntent intent, EventSourceType sourceType) {
        CalendarEvent event = new CalendarEvent();
        event.setUserId(userId);
        event.setTitle(intent.title());
        event.setStartTime(intent.startTime());
        event.setEndTime(intent.endTime());
        event.setRemindAt(intent.remindAt());
        event.setSourceType(sourceType);
        event.setSourceText(intent.sourceText());
        event.setStatus(EventStatus.SCHEDULED);

        CalendarEvent saved = repository.save(event);
        reminderSchedulerService.schedule(saved);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<CalendarEvent> list(String userId, LocalDateTime from, LocalDateTime to) {
        return repository.findByUserIdAndStartTimeBetweenOrderByStartTimeAsc(userId, from, to);
    }

    @Transactional(readOnly = true)
    public CalendarEvent get(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new CalendarEventNotFoundException(id));
    }

    @Transactional
    public void cancel(String id) {
        CalendarEvent event = get(id);
        event.setStatus(EventStatus.CANCELLED);
        repository.save(event);
        reminderSchedulerService.cancel(id);
    }
}
