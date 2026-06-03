package com.example.voicecalendar.reminder;

import com.example.voicecalendar.calendar.CalendarEvent;
import com.example.voicecalendar.calendar.CalendarEventRepository;
import com.example.voicecalendar.calendar.EventStatus;
import com.example.voicecalendar.config.AppProperties;
import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReminderSchedulerService {

    private static final Logger log = LoggerFactory.getLogger(ReminderSchedulerService.class);

    private final TaskScheduler taskScheduler;
    private final CalendarEventRepository repository;
    private final AppProperties appProperties;
    private final Map<String, ScheduledFuture<?>> scheduledTasks = new ConcurrentHashMap<>();

    public ReminderSchedulerService(
            TaskScheduler taskScheduler,
            CalendarEventRepository repository,
            AppProperties appProperties
    ) {
        this.taskScheduler = taskScheduler;
        this.repository = repository;
        this.appProperties = appProperties;
    }

    @PostConstruct
    void restoreFutureReminders() {
        repository.findByStatusAndRemindAtAfter(EventStatus.SCHEDULED, LocalDateTime.now())
                .forEach(this::schedule);
    }

    public void schedule(CalendarEvent event) {
        cancel(event.getId());
        if (event.getStatus() != EventStatus.SCHEDULED || event.getRemindAt().isBefore(LocalDateTime.now())) {
            return;
        }

        ScheduledFuture<?> future = taskScheduler.schedule(
                () -> triggerReminder(event.getId()),
                event.getRemindAt().atZone(appProperties.getTimeZone()).toInstant()
        );
        scheduledTasks.put(event.getId(), future);
        log.info("Scheduled reminder eventId={}, remindAt={}", event.getId(), event.getRemindAt());
    }

    public void cancel(String eventId) {
        ScheduledFuture<?> future = scheduledTasks.remove(eventId);
        if (future != null) {
            future.cancel(false);
        }
    }

    @Transactional
    public void triggerReminder(String eventId) {
        repository.findById(eventId)
                .filter(event -> event.getStatus() == EventStatus.SCHEDULED)
                .ifPresent(event -> {
                    event.setStatus(EventStatus.REMINDED);
                    event.setRemindedAt(LocalDateTime.now());
                    repository.save(event);
                    scheduledTasks.remove(eventId);
                    log.info("Reminder fired: userId={}, title={}, startTime={}",
                            event.getUserId(), event.getTitle(), event.getStartTime());
                });
    }
}
