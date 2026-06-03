package com.example.voicecalendar.calendar;

public class CalendarEventNotFoundException extends RuntimeException {

    public CalendarEventNotFoundException(String id) {
        super("未找到日历事件: " + id);
    }
}
