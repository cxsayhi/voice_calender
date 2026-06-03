package com.example.voicecalendar.agent;

import com.example.voicecalendar.config.AppProperties;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class NaturalLanguageCalendarParser implements CalendarIntentParser {

    private static final Pattern DATE_PATTERN = Pattern.compile("(?:(\\d{4})年)?(\\d{1,2})月(\\d{1,2})(?:日|号)?");
    private static final Pattern WEEK_PATTERN = Pattern.compile("(下周|本周|这周|周|星期)([一二三四五六日天])");
    private static final Pattern TIME_PATTERN = Pattern.compile(
            "(?:(凌晨|早上|上午|中午|下午|晚上|夜里)\\s*)?(\\d{1,2})(?:(?:[:：](\\d{1,2}))|(?:[点时](?:(半)|(\\d{1,2})分?)?))"
    );
    private static final Pattern LEAD_PATTERN = Pattern.compile("提前(\\d+)(分钟|小时|天)");
    private static final Map<String, DayOfWeek> WEEK_DAYS = Map.of(
            "一", DayOfWeek.MONDAY,
            "二", DayOfWeek.TUESDAY,
            "三", DayOfWeek.WEDNESDAY,
            "四", DayOfWeek.THURSDAY,
            "五", DayOfWeek.FRIDAY,
            "六", DayOfWeek.SATURDAY,
            "日", DayOfWeek.SUNDAY,
            "天", DayOfWeek.SUNDAY
    );

    private final AppProperties appProperties;

    public NaturalLanguageCalendarParser(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    @Override
    public CalendarIntent parse(String text, Clock clock) {
        String normalized = normalize(text);
        LocalDateTime now = LocalDateTime.now(clock);

        ParsedTime parsedTime = parseTime(normalized)
                .orElseThrow(() -> new CalendarIntentException("没有识别到提醒时间，请补充类似“明天6点”的时间信息"));
        LocalDate date = parseDate(normalized, now.toLocalDate())
                .orElse(now.toLocalDate());

        LocalDateTime startTime = LocalDateTime.of(date, parsedTime.time());
        if (!hasExplicitDate(normalized) && !startTime.isAfter(now)) {
            startTime = startTime.plusDays(1);
        }

        LocalDateTime endTime = startTime.plusMinutes(appProperties.getReminder().getDefaultDurationMinutes());
        LocalDateTime remindAt = startTime.minusMinutes(parseLeadMinutes(normalized).orElse(0));
        String title = extractTitle(normalized);

        if (title.isBlank()) {
            throw new CalendarIntentException("没有识别到事件内容，请补充要提醒的事情");
        }

        return new CalendarIntent(
                AgentAction.CREATE_EVENT,
                title,
                startTime,
                endTime,
                remindAt,
                text
        );
    }

    private String normalize(String text) {
        if (text == null) {
            throw new CalendarIntentException("输入内容不能为空");
        }
        String normalized = text.trim()
                .replaceAll("[，,。.!！?？]", " ")
                .replaceAll("\\s+", "");
        if (normalized.isBlank()) {
            throw new CalendarIntentException("输入内容不能为空");
        }
        return normalized;
    }

    private Optional<ParsedTime> parseTime(String text) {
        Matcher matcher = TIME_PATTERN.matcher(text);
        ParsedTime latest = null;
        while (matcher.find()) {
            int hour = Integer.parseInt(matcher.group(2));
            int minute = 0;
            if (matcher.group(3) != null) {
                minute = Integer.parseInt(matcher.group(3));
            } else if (matcher.group(4) != null) {
                minute = 30;
            } else if (matcher.group(5) != null) {
                minute = Integer.parseInt(matcher.group(5));
            }
            hour = adjustHour(hour, matcher.group(1));
            if (hour >= 0 && hour <= 23 && minute >= 0 && minute <= 59) {
                latest = new ParsedTime(LocalTime.of(hour, minute));
            }
        }
        return Optional.ofNullable(latest);
    }

    private int adjustHour(int hour, String period) {
        if (period == null) {
            return hour;
        }
        return switch (period) {
            case "下午", "晚上", "夜里" -> hour < 12 ? hour + 12 : hour;
            case "中午" -> hour < 11 ? hour + 12 : hour;
            default -> hour;
        };
    }

    private Optional<LocalDate> parseDate(String text, LocalDate today) {
        if (text.contains("后天")) {
            return Optional.of(today.plusDays(2));
        }
        if (text.contains("明天")) {
            return Optional.of(today.plusDays(1));
        }
        if (text.contains("今天")) {
            return Optional.of(today);
        }

        Matcher dateMatcher = DATE_PATTERN.matcher(text);
        if (dateMatcher.find()) {
            int year = dateMatcher.group(1) == null ? today.getYear() : Integer.parseInt(dateMatcher.group(1));
            int month = Integer.parseInt(dateMatcher.group(2));
            int day = Integer.parseInt(dateMatcher.group(3));
            LocalDate date = LocalDate.of(year, month, day);
            if (dateMatcher.group(1) == null && date.isBefore(today)) {
                date = date.plusYears(1);
            }
            return Optional.of(date);
        }

        Matcher weekMatcher = WEEK_PATTERN.matcher(text);
        if (weekMatcher.find()) {
            DayOfWeek target = WEEK_DAYS.get(weekMatcher.group(2));
            LocalDate date = today.with(TemporalAdjusters.nextOrSame(target));
            if ("下周".equals(weekMatcher.group(1))) {
                date = today.with(TemporalAdjusters.next(target));
            }
            return Optional.of(date);
        }

        return Optional.empty();
    }

    private boolean hasExplicitDate(String text) {
        return text.contains("今天")
                || text.contains("明天")
                || text.contains("后天")
                || DATE_PATTERN.matcher(text).find()
                || WEEK_PATTERN.matcher(text).find();
    }

    private Optional<Integer> parseLeadMinutes(String text) {
        Matcher matcher = LEAD_PATTERN.matcher(text);
        if (!matcher.find()) {
            return Optional.empty();
        }
        int amount = Integer.parseInt(matcher.group(1));
        return Optional.of(switch (matcher.group(2)) {
            case "小时" -> amount * 60;
            case "天" -> amount * 24 * 60;
            default -> amount;
        });
    }

    private String extractTitle(String text) {
        String title = text;
        title = DATE_PATTERN.matcher(title).replaceAll("");
        title = WEEK_PATTERN.matcher(title).replaceAll("");
        title = LEAD_PATTERN.matcher(title).replaceAll("");
        title = TIME_PATTERN.matcher(title).replaceAll("");
        title = title.replace("今天", "")
                .replace("明天", "")
                .replace("后天", "")
                .replace("请", "")
                .replace("帮我", "")
                .replace("设置", "")
                .replace("创建", "")
                .replace("添加", "")
                .replace("一个", "")
                .replace("日程", "")
                .replace("事件", "");

        int remindIndex = title.lastIndexOf("提醒我");
        if (remindIndex >= 0) {
            title = title.substring(remindIndex + "提醒我".length());
        } else {
            int shortRemindIndex = title.lastIndexOf("提醒");
            if (shortRemindIndex >= 0) {
                title = title.substring(shortRemindIndex + "提醒".length());
            }
        }
        return title.strip();
    }

    private record ParsedTime(LocalTime time) {
    }
}
